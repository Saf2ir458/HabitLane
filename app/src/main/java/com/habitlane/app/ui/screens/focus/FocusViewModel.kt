package com.habitlane.app.ui.screens.focus

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.habitlane.app.data.local.HabitLaneDatabase
import com.habitlane.app.data.local.UserPreferencesManager
import com.habitlane.app.data.local.entity.FocusSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

enum class FocusMode(val title: String) {
    FOCUS("Focus Sprint"),
    SHORT_BREAK("Short Break"),
    LONG_BREAK("Long Break")
}

@Immutable
data class FocusUiState(
    val currentMode: FocusMode = FocusMode.FOCUS,
    val focusDurationMinutes: Int = 25,
    val shortBreakDurationMinutes: Int = 5,
    val longBreakDurationMinutes: Int = 15,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val completedSessionsToday: Int = 0,
    val totalFocusMinutesToday: Int = 0,
    val targetSessions: Int = 4,
    val dayStreak: Int = 0
) {
    fun durationSecondsForMode(mode: FocusMode): Int = when (mode) {
        FocusMode.FOCUS -> focusDurationMinutes * 60
        FocusMode.SHORT_BREAK -> shortBreakDurationMinutes * 60
        FocusMode.LONG_BREAK -> longBreakDurationMinutes * 60
    }

    val currentModeTotalSeconds: Int
        get() = durationSecondsForMode(currentMode)

    val progress: Float
        get() = if (currentModeTotalSeconds > 0) {
            (1f - (remainingSeconds.toFloat() / currentModeTotalSeconds.toFloat())).coerceIn(0f, 1f)
        } else 0f

    val formattedTime: String
        get() {
            val minutes = remainingSeconds / 60
            val seconds = remainingSeconds % 60
            return "%02d:%02d".format(minutes, seconds)
        }
}

class FocusViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HabitLaneDatabase.getDatabase(application)
    private val focusSessionDao = db.focusSessionDao()
    private val userPrefs = UserPreferencesManager.getInstance(application)

    private val _uiState = MutableStateFlow(
        FocusUiState(
            focusDurationMinutes = userPrefs.focusDurationMinutes.value,
            shortBreakDurationMinutes = userPrefs.shortBreakDurationMinutes.value,
            longBreakDurationMinutes = userPrefs.longBreakDurationMinutes.value,
            remainingSeconds = userPrefs.focusDurationMinutes.value * 60
        )
    )
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            focusSessionDao.getAllSessionsFlow().collect { allSessions ->
                val zoneId = ZoneId.systemDefault()
                val today = LocalDate.now()
                val startOfDay = LocalDateTime.of(today, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
                val endOfDay = LocalDateTime.of(today, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()

                val todaySessions = allSessions.filter { it.timestamp in startOfDay..endOfDay }
                val todayMinutes = todaySessions.sumOf { it.durationMinutes }
                val todayCycles = todaySessions.size

                val distinctDates = allSessions.map {
                    Instant.ofEpochMilli(it.timestamp).atZone(zoneId).toLocalDate()
                }.toSet()

                var streak = 0
                var checkDate = if (distinctDates.contains(today)) today else today.minusDays(1)
                while (distinctDates.contains(checkDate)) {
                    streak++
                    checkDate = checkDate.minusDays(1)
                }

                _uiState.update { current ->
                    current.copy(
                        completedSessionsToday = todayCycles,
                        totalFocusMinutesToday = todayMinutes,
                        dayStreak = streak
                    )
                }
            }
        }
    }

    fun selectMode(mode: FocusMode) {
        pause()
        _uiState.update {
            it.copy(
                currentMode = mode,
                remainingSeconds = it.durationSecondsForMode(mode),
                isRunning = false
            )
        }
    }

    fun updateTimerDurations(
        focusMinutes: Int,
        shortBreakMinutes: Int,
        longBreakMinutes: Int
    ) {
        val f = focusMinutes.coerceIn(1, 240)
        val sb = shortBreakMinutes.coerceIn(1, 60)
        val lb = longBreakMinutes.coerceIn(1, 90)
        userPrefs.setFocusTimerDurations(f, sb, lb)
        pause()
        _uiState.update { current ->
            val updated = current.copy(
                focusDurationMinutes = f,
                shortBreakDurationMinutes = sb,
                longBreakDurationMinutes = lb,
                isRunning = false
            )
            updated.copy(remainingSeconds = updated.durationSecondsForMode(updated.currentMode))
        }
    }

    fun start() {
        if (_uiState.value.isRunning) return
        _uiState.update { it.copy(isRunning = true) }
        timerJob = viewModelScope.launch {
            while (isActive && _uiState.value.remainingSeconds > 0) {
                delay(1000L)
                _uiState.update { current ->
                    val newRemaining = current.remainingSeconds - 1
                    if (newRemaining <= 0) {
                        onTimerFinished()
                        current.copy(remainingSeconds = 0, isRunning = false)
                    } else {
                        current.copy(remainingSeconds = newRemaining)
                    }
                }
            }
        }
    }

    fun pause() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update { it.copy(isRunning = false) }
    }

    fun toggleStartPause() {
        if (_uiState.value.isRunning) {
            pause()
        } else {
            start()
        }
    }

    fun reset() {
        pause()
        _uiState.update {
            it.copy(
                remainingSeconds = it.currentModeTotalSeconds,
                isRunning = false
            )
        }
    }

    fun skip() {
        pause()
        val nextMode = when (_uiState.value.currentMode) {
            FocusMode.FOCUS -> {
                val newSessions = _uiState.value.completedSessionsToday + 1
                if (newSessions % 4 == 0) FocusMode.LONG_BREAK else FocusMode.SHORT_BREAK
            }
            FocusMode.SHORT_BREAK, FocusMode.LONG_BREAK -> FocusMode.FOCUS
        }
        selectMode(nextMode)
    }

    private fun onTimerFinished() {
        pause()
        vibratePhone()
        try {
            com.habitlane.app.ui.util.SoundManager.getInstance(getApplication()).playTimerBell()
        } catch (_: Exception) {}

        val currentSnapshot = _uiState.value
        val wasFocusMode = currentSnapshot.currentMode == FocusMode.FOCUS
        if (wasFocusMode) {
            val durationMins = currentSnapshot.focusDurationMinutes
            userPrefs.awardXp(30)
            viewModelScope.launch(Dispatchers.IO) {
                focusSessionDao.insertSession(
                    FocusSession(
                        timestamp = System.currentTimeMillis(),
                        durationMinutes = durationMins
                    )
                )
            }
        }

        _uiState.update { current ->
            if (current.currentMode == FocusMode.FOCUS) {
                val newSessions = current.completedSessionsToday + 1
                val nextMode = if (newSessions % current.targetSessions == 0) FocusMode.LONG_BREAK else FocusMode.SHORT_BREAK
                current.copy(
                    currentMode = nextMode,
                    remainingSeconds = current.durationSecondsForMode(nextMode),
                    isRunning = false
                )
            } else {
                current.copy(
                    currentMode = FocusMode.FOCUS,
                    remainingSeconds = current.durationSecondsForMode(FocusMode.FOCUS),
                    isRunning = false
                )
            }
        }
    }

    private fun vibratePhone() {
        try {
            val context = getApplication<Application>()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400), -1)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                @Suppress("DEPRECATION")
                vibrator?.vibrate(longArrayOf(0, 400, 200, 400), -1)
            }
        } catch (_: Exception) {
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
