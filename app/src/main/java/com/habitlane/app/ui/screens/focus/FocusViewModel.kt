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
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.ui.util.FocusSoundEngine
import com.habitlane.app.ui.util.FocusSoundscape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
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
    val dayStreak: Int = 0,
    val soundscape: FocusSoundscape = FocusSoundscape.BROWN_NOISE,
    val strictMode: Boolean = false,
    val linkedTask: TaskItem? = null,
    val activeTasks: List<TaskItem> = emptyList()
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

    val formattedDigitalLedgerTime: String
        get() {
            val hours = remainingSeconds / 3600
            val minutes = (remainingSeconds % 3600) / 60
            val seconds = remainingSeconds % 60
            return if (hours > 0) {
                "%d:%02d:%02d".format(hours, minutes, seconds)
            } else {
                "%02d:%02d".format(minutes, seconds)
            }
        }
}

class FocusViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HabitLaneDatabase.getDatabase(application)
    private val focusSessionDao = db.focusSessionDao()
    private val taskDao = db.taskDao()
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
            focusSessionDao.getAllSessionsFlow()
                .flowOn(Dispatchers.Default)
                .collect { allSessions ->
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

        viewModelScope.launch {
            taskDao.getAllTasksFlow()
                .flowOn(Dispatchers.Default)
                .collect { allTasks ->
                    val pending = allTasks.filter { !it.isCompleted }
                        .sortedWith(compareByDescending<TaskItem> { it.priority }.thenBy { it.scheduledTime ?: Long.MAX_VALUE })
                    _uiState.update { current ->
                        val updatedLinked = current.linkedTask?.let { prev ->
                            pending.firstOrNull { it.id == prev.id }
                                ?: pending.firstOrNull { it.title.equals(prev.title, ignoreCase = true) }
                                ?: prev
                        } ?: pending.firstOrNull()
                        current.copy(
                            activeTasks = pending,
                            linkedTask = updatedLinked
                        )
                    }
                }
        }
    }

    fun selectTask(task: TaskItem, autoStart: Boolean = false) {
        val taskMins = task.durationMinutes.coerceIn(1, 240)
        if (autoStart || !_uiState.value.isRunning) {
            pause()
            _uiState.update {
                it.copy(
                    linkedTask = task,
                    currentMode = FocusMode.FOCUS,
                    focusDurationMinutes = taskMins,
                    remainingSeconds = taskMins * 60,
                    isRunning = false
                )
            }
            if (autoStart) {
                userPrefs.awardXp(
                    basePoints = 15,
                    sourceTitle = "Timer Started: ${task.title} (${taskMins}m)",
                    triggerCelebration = true
                )
                start()
            }
        } else {
            _uiState.update { it.copy(linkedTask = task) }
        }
    }

    fun startForCustomTask(title: String, durationMinutes: Int, priority: Int = 2) {
        val taskMins = durationMinutes.coerceIn(1, 240)
        pause()
        val tempTask = TaskItem(
            id = -1L,
            title = title,
            durationMinutes = taskMins,
            priority = priority
        )
        _uiState.update {
            it.copy(
                linkedTask = tempTask,
                currentMode = FocusMode.FOCUS,
                focusDurationMinutes = taskMins,
                remainingSeconds = taskMins * 60,
                isRunning = false
            )
        }
        userPrefs.awardXp(
            basePoints = 15,
            sourceTitle = "Timer Started: $title (${taskMins}m)",
            triggerCelebration = true
        )
        start()
    }

    fun completeLinkedTask() {
        val task = _uiState.value.linkedTask ?: return
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.updateTask(task.copy(isCompleted = true))
            val basePoints = when (task.priority) {
                3 -> 30
                2 -> 20
                else -> 15
            }
            userPrefs.awardXp(
                basePoints = basePoints,
                sourceTitle = task.title,
                triggerCelebration = true
            )
        }
    }

    fun cycleSoundscape() {
        val entries = FocusSoundscape.entries
        val nextIndex = (entries.indexOf(_uiState.value.soundscape) + 1) % entries.size
        setSoundscape(entries[nextIndex])
    }

    fun setSoundscape(soundscape: FocusSoundscape) {
        _uiState.update { it.copy(soundscape = soundscape) }
        if (_uiState.value.isRunning) {
            if (soundscape == FocusSoundscape.OFF) {
                FocusSoundEngine.stop()
            } else {
                FocusSoundEngine.stop()
                FocusSoundEngine.start(soundscape)
            }
        }
    }

    fun toggleStrictMode() {
        _uiState.update { it.copy(strictMode = !it.strictMode) }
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
        if (_uiState.value.soundscape != FocusSoundscape.OFF) {
            FocusSoundEngine.start(_uiState.value.soundscape)
        }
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
        FocusSoundEngine.stop()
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
            val taskLabel = currentSnapshot.linkedTask?.title ?: "Deep Focus Session (${durationMins}m)"
            userPrefs.awardXp(
                basePoints = 35,
                sourceTitle = taskLabel,
                triggerCelebration = true
            )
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
        FocusSoundEngine.stop()
    }
}
