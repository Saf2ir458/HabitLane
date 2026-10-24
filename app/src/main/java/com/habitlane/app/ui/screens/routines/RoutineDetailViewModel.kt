package com.habitlane.app.ui.screens.routines

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.habitlane.app.data.local.HabitLaneDatabase
import com.habitlane.app.data.local.UserPreferencesManager
import com.habitlane.app.data.local.entity.RoutineStep
import com.habitlane.app.data.repository.RoutineRepositoryImpl
import com.habitlane.app.domain.repository.RoutineRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Immutable
data class LivePlayerState(
    val isActive: Boolean = false,
    val isRunning: Boolean = false,
    val currentStepIndex: Int = 0,
    val remainingSeconds: Int = 0,
    val totalStepSeconds: Int = 0,
    val celebrationMessage: String? = null
) {
    val progress: Float
        get() = if (totalStepSeconds > 0) {
            1f - (remainingSeconds.toFloat() / totalStepSeconds.toFloat()).coerceIn(0f, 1f)
        } else 0f

    val formattedTime: String
        get() {
            val mins = remainingSeconds / 60
            val secs = remainingSeconds % 60
            return "%02d:%02d".format(mins, secs)
        }
}

@Immutable
data class RoutineDetailUiState(
    val routineId: Long = 1L,
    val routineTitle: String = "Routine",
    val accentColorHex: String = "#FF6B2B",
    val steps: List<RoutineStep> = emptyList(),
    val completedStepsCount: Int = 0,
    val totalStepsCount: Int = 0,
    val totalDurationMinutes: Int = 0,
    val completionPercentage: Float = 0f,
    val livePlayer: LivePlayerState = LivePlayerState()
)

@OptIn(ExperimentalCoroutinesApi::class)
class RoutineDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HabitLaneDatabase.getDatabase(application)
    private val userPrefs = UserPreferencesManager.getInstance(application)
    private val routineRepository: RoutineRepository = RoutineRepositoryImpl(db.routineStepDao())

    private val routineIdFlow = MutableStateFlow(1L)
    private val routineTitleFlow = MutableStateFlow("Routine")
    private val accentColorHexFlow = MutableStateFlow("#FF6B2B")
    private val livePlayerFlow = MutableStateFlow(LivePlayerState())

    private var timerJob: Job? = null

    fun initialize(routineId: Long, routineTitle: String, accentColorHex: String) {
        routineIdFlow.value = routineId
        if (routineTitle.isNotBlank()) routineTitleFlow.value = routineTitle
        if (accentColorHex.isNotBlank()) accentColorHexFlow.value = accentColorHex
    }

    val uiState: StateFlow<RoutineDetailUiState> = combine(
        routineIdFlow,
        routineTitleFlow,
        accentColorHexFlow
    ) { id, title, color ->
        Triple(id, title, color)
    }.flatMapLatest { (id, title, color) ->
        combine(
            routineRepository.getStepsForRoutineFlow(id),
            livePlayerFlow
        ) { steps, player ->
            val completed = steps.count { it.isCompleted }
            val total = steps.size
            val duration = steps.sumOf { it.durationMinutes }
            val progress = if (total > 0) completed.toFloat() / total.toFloat() else 0f
            RoutineDetailUiState(
                routineId = id,
                routineTitle = title,
                accentColorHex = color,
                steps = steps,
                completedStepsCount = completed,
                totalStepsCount = total,
                totalDurationMinutes = duration,
                completionPercentage = progress,
                livePlayer = player
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RoutineDetailUiState()
    )

    fun startLiveRoutine() {
        val steps = uiState.value.steps
        if (steps.isEmpty()) return

        // Find first incomplete step or start at 0
        val startIndex = steps.indexOfFirst { !it.isCompleted }.takeIf { it >= 0 } ?: 0
        val step = steps[startIndex]
        val seconds = (step.durationMinutes.coerceAtLeast(1)) * 60

        livePlayerFlow.value = LivePlayerState(
            isActive = true,
            isRunning = true,
            currentStepIndex = startIndex,
            remainingSeconds = seconds,
            totalStepSeconds = seconds,
            celebrationMessage = null
        )
        startStepCountdown()
    }

    fun stopLiveRoutine() {
        timerJob?.cancel()
        timerJob = null
        livePlayerFlow.value = LivePlayerState(isActive = false)
    }

    fun toggleLivePauseResume() {
        val current = livePlayerFlow.value
        if (!current.isActive) return
        if (current.isRunning) {
            timerJob?.cancel()
            timerJob = null
            livePlayerFlow.value = current.copy(isRunning = false)
        } else {
            livePlayerFlow.value = current.copy(isRunning = true)
            startStepCountdown()
        }
    }

    fun addOneMinuteToCurrentStep() {
        val current = livePlayerFlow.value
        if (!current.isActive) return
        livePlayerFlow.value = current.copy(
            remainingSeconds = current.remainingSeconds + 60,
            totalStepSeconds = current.totalStepSeconds + 60
        )
    }

    fun completeCurrentLiveStepAndAdvance(onRoutineFinished: () -> Unit = {}) {
        val steps = uiState.value.steps
        val current = livePlayerFlow.value
        if (!current.isActive || steps.isEmpty()) return

        timerJob?.cancel()
        timerJob = null

        val idx = current.currentStepIndex.coerceIn(0, steps.lastIndex)
        val step = steps[idx]

        viewModelScope.launch {
            if (!step.isCompleted) {
                routineRepository.updateStep(step.copy(isCompleted = true))
                userPrefs.awardXp(10)
            }

            val nextIndex = idx + 1
            if (nextIndex < steps.size) {
                val nextStep = steps[nextIndex]
                val nextSeconds = (nextStep.durationMinutes.coerceAtLeast(1)) * 60
                livePlayerFlow.value = current.copy(
                    isRunning = true,
                    currentStepIndex = nextIndex,
                    remainingSeconds = nextSeconds,
                    totalStepSeconds = nextSeconds
                )
                startStepCountdown()
            } else {
                val bonusXp = userPrefs.recordLiveRoutineCompletion()
                livePlayerFlow.value = LivePlayerState(
                    isActive = false,
                    celebrationMessage = "Routine Complete! +$bonusXp XP earned"
                )
                onRoutineFinished()
            }
        }
    }

    fun skipCurrentLiveStep() {
        val steps = uiState.value.steps
        val current = livePlayerFlow.value
        if (!current.isActive || steps.isEmpty()) return

        timerJob?.cancel()
        timerJob = null

        val nextIndex = current.currentStepIndex + 1
        if (nextIndex < steps.size) {
            val nextStep = steps[nextIndex]
            val nextSeconds = (nextStep.durationMinutes.coerceAtLeast(1)) * 60
            livePlayerFlow.value = current.copy(
                isRunning = true,
                currentStepIndex = nextIndex,
                remainingSeconds = nextSeconds,
                totalStepSeconds = nextSeconds
            )
            startStepCountdown()
        } else {
            stopLiveRoutine()
        }
    }

    fun clearCelebrationMessage() {
        livePlayerFlow.value = livePlayerFlow.value.copy(celebrationMessage = null)
    }

    private fun startStepCountdown() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive && livePlayerFlow.value.isActive && livePlayerFlow.value.isRunning) {
                delay(1000L)
                val curr = livePlayerFlow.value
                if (curr.remainingSeconds > 1) {
                    livePlayerFlow.value = curr.copy(remainingSeconds = curr.remainingSeconds - 1)
                } else {
                    completeCurrentLiveStepAndAdvance()
                    break
                }
            }
        }
    }

    fun toggleStep(step: RoutineStep) {
        viewModelScope.launch {
            val markingDone = !step.isCompleted
            routineRepository.updateStep(step.copy(isCompleted = markingDone))
            if (markingDone) {
                userPrefs.awardXp(10)
            }
        }
    }

    fun addStep(title: String, durationMinutes: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val currentSteps = uiState.value.steps
            val nextOrderIndex = if (currentSteps.isEmpty()) 0 else (currentSteps.maxOf { it.orderIndex } + 1)
            routineRepository.insertStep(
                RoutineStep(
                    routineId = routineIdFlow.value,
                    title = title.trim(),
                    durationMinutes = durationMinutes,
                    isCompleted = false,
                    orderIndex = nextOrderIndex
                )
            )
        }
    }

    fun deleteStep(step: RoutineStep) {
        viewModelScope.launch {
            routineRepository.deleteStep(step)
        }
    }

    fun resetAllSteps() {
        viewModelScope.launch {
            stopLiveRoutine()
            routineRepository.resetStepsForRoutine(routineIdFlow.value)
        }
    }

    fun deleteRoutine(onDeleted: () -> Unit) {
        viewModelScope.launch {
            stopLiveRoutine()
            val id = routineIdFlow.value
            db.routineStepDao().deleteStepsForRoutine(id)
            db.routineDao().deleteRoutineById(id)
            onDeleted()
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
