package com.habitlane.app.ui.screens.routines

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.habitlane.app.data.local.HabitLaneDatabase
import com.habitlane.app.data.local.entity.RoutineStep
import com.habitlane.app.data.repository.RoutineRepositoryImpl
import com.habitlane.app.domain.repository.RoutineRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class RoutineDetailUiState(
    val routineId: Long = 1L,
    val routineTitle: String = "Routine",
    val accentColorHex: String = "#6366F1",
    val steps: List<RoutineStep> = emptyList(),
    val completedStepsCount: Int = 0,
    val totalStepsCount: Int = 0,
    val totalDurationMinutes: Int = 0,
    val completionPercentage: Float = 0f
)

@OptIn(ExperimentalCoroutinesApi::class)
class RoutineDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HabitLaneDatabase.getDatabase(application)
    private val routineRepository: RoutineRepository = RoutineRepositoryImpl(db.routineStepDao())

    private val routineIdFlow = MutableStateFlow(1L)
    private val routineTitleFlow = MutableStateFlow("Routine")
    private val accentColorHexFlow = MutableStateFlow("#6366F1")

    fun initialize(routineId: Long, routineTitle: String, accentColorHex: String) {
        routineIdFlow.value = routineId
        if (routineTitle.isNotBlank()) routineTitleFlow.value = routineTitle
        if (accentColorHex.isNotBlank()) accentColorHexFlow.value = accentColorHex
    }

    val uiState: StateFlow<RoutineDetailUiState> = kotlinx.coroutines.flow.combine(
        routineIdFlow,
        routineTitleFlow,
        accentColorHexFlow
    ) { id, title, color ->
        Triple(id, title, color)
    }.flatMapLatest { (id, title, color) ->
        routineRepository.getStepsForRoutineFlow(id).map { steps ->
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
                completionPercentage = progress
            )
        }
    }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = RoutineDetailUiState()
        )

    fun toggleStep(step: RoutineStep) {
        viewModelScope.launch {
            routineRepository.updateStep(step.copy(isCompleted = !step.isCompleted))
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
            routineRepository.resetStepsForRoutine(routineIdFlow.value)
        }
    }

    fun deleteRoutine(onDeleted: () -> Unit) {
        viewModelScope.launch {
            val id = routineIdFlow.value
            db.routineStepDao().deleteStepsForRoutine(id)
            db.routineDao().deleteRoutineById(id)
            onDeleted()
        }
    }
}
