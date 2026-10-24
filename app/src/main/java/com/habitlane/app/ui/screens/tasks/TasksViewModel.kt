package com.habitlane.app.ui.screens.tasks

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.habitlane.app.data.local.HabitLaneDatabase
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TaskSet
import com.habitlane.app.data.repository.TaskRepositoryImpl
import com.habitlane.app.data.repository.TimeBlockRepositoryImpl
import com.habitlane.app.domain.usecase.ScheduleDayUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

enum class TaskFilter {
    ALL,
    TODAY,
    UPCOMING,
    COMPLETED
}

@Immutable
data class TasksUiState(
    val tasks: List<TaskItem> = emptyList(),
    val taskSets: List<TaskSet> = emptyList(),
    val selectedFilter: TaskFilter = TaskFilter.ALL,
    val searchQuery: String = "",
    val isScheduling: Boolean = false,
    val scheduleSuccessMessage: String? = null
)

class TasksViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HabitLaneDatabase.getDatabase(application)
    private val taskRepository = TaskRepositoryImpl(db.taskDao(), db.taskSetDao())
    private val timeBlockRepository = TimeBlockRepositoryImpl(db.timeBlockDao())
    private val scheduleDayUseCase = ScheduleDayUseCase(taskRepository, timeBlockRepository)

    private val selectedFilterFlow = MutableStateFlow(TaskFilter.ALL)
    private val searchQueryFlow = MutableStateFlow("")
    private val isSchedulingFlow = MutableStateFlow(false)
    private val scheduleSuccessFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TasksUiState>

    init {
        val allTasksFlow = taskRepository.getAllTasksFlow()
        val allSetsFlow = taskRepository.getAllTaskSetsFlow()

        val filteredTasksFlow = combine(
            allTasksFlow,
            selectedFilterFlow,
            searchQueryFlow
        ) { tasks, filter, query ->
            val today = LocalDate.now()
            val zoneId = ZoneId.systemDefault()
            val startOfDay = LocalDateTime.of(today, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
            val endOfDay = LocalDateTime.of(today, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()

            tasks.filter { task ->
                val matchesQuery = query.isBlank() || task.title.contains(query, ignoreCase = true)
                val matchesFilter = when (filter) {
                    TaskFilter.ALL -> !task.isCompleted
                    TaskFilter.TODAY -> !task.isCompleted && task.scheduledTime != null && task.scheduledTime in startOfDay..endOfDay
                    TaskFilter.UPCOMING -> !task.isCompleted && (task.scheduledTime == null || task.scheduledTime > endOfDay)
                    TaskFilter.COMPLETED -> task.isCompleted
                }
                matchesQuery && matchesFilter
            }
        }

        val filterAndQueryFlow = combine(selectedFilterFlow, searchQueryFlow) { filter, query ->
            Pair(filter, query)
        }

        uiState = combine(
            filteredTasksFlow,
            allSetsFlow,
            filterAndQueryFlow,
            isSchedulingFlow,
            scheduleSuccessFlow
        ) { filteredTasks, sets, filterAndQuery, scheduling, message ->
            TasksUiState(
                tasks = filteredTasks,
                taskSets = sets,
                selectedFilter = filterAndQuery.first,
                searchQuery = filterAndQuery.second,
                isScheduling = scheduling,
                scheduleSuccessMessage = message
            )
        }.flowOn(Dispatchers.Default).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TasksUiState()
        )
    }

    private val userPrefs = com.habitlane.app.data.local.UserPreferencesManager.getInstance(application)

    fun setFilter(filter: TaskFilter) {
        selectedFilterFlow.value = filter
    }

    fun setSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun toggleTask(task: TaskItem) {
        viewModelScope.launch(Dispatchers.IO) {
            val markingDone = !task.isCompleted
            taskRepository.updateTask(task.copy(isCompleted = markingDone))
            if (markingDone) {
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
    }

    fun updateTask(updatedTask: TaskItem) {
        viewModelScope.launch(Dispatchers.IO) {
            taskRepository.updateTask(updatedTask)
        }
    }

    fun deleteTask(task: TaskItem) {
        viewModelScope.launch(Dispatchers.IO) {
            taskRepository.deleteTask(task)
        }
    }

    fun restoreTask(task: TaskItem) {
        viewModelScope.launch(Dispatchers.IO) {
            taskRepository.insertTask(task)
        }
    }

    fun addTask(
        title: String,
        durationMinutes: Int,
        taskSetId: Long? = null,
        priority: Int = 2,
        notes: String? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val todayNineAm = LocalDateTime.of(LocalDate.now(), LocalTime.of(9, 0))
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
            taskRepository.insertTask(
                TaskItem(
                    title = title.trim(),
                    durationMinutes = durationMinutes,
                    taskSetId = taskSetId,
                    priority = priority,
                    scheduledTime = todayNineAm,
                    notes = notes
                )
            )
            scheduleDayUseCase(date = LocalDate.now())
        }
    }

    fun addVoiceParsedTask(
        title: String,
        targetDate: LocalDate,
        scheduledHour: Int = 9,
        scheduledMinute: Int = 0,
        durationMinutes: Int = 30,
        priority: Int = 2,
        category: String = "Personal"
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val scheduledInstant = LocalDateTime.of(
                targetDate,
                LocalTime.of(scheduledHour.coerceIn(0, 23), scheduledMinute.coerceIn(0, 59))
            ).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

            taskRepository.insertTask(
                TaskItem(
                    title = title.trim(),
                    durationMinutes = durationMinutes.coerceIn(1, 240),
                    priority = priority.coerceIn(1, 3),
                    scheduledTime = scheduledInstant,
                    notes = category,
                    isCompleted = false
                )
            )
            scheduleDayUseCase(date = targetDate)
            val prioLabel = when (priority) {
                3 -> "High Priority"
                1 -> "Low Priority"
                else -> "Medium"
            }
            val dateLabel = when (targetDate) {
                LocalDate.now() -> "Today"
                LocalDate.now().plusDays(1) -> "Tomorrow"
                else -> targetDate.toString()
            }
            scheduleSuccessFlow.value = "Voice scheduled \"${title.trim()}\" • $dateLabel • ${durationMinutes}m • $prioLabel"
        }
    }

    fun autoScheduleToday() {
        viewModelScope.launch(Dispatchers.IO) {
            isSchedulingFlow.value = true
            val scheduled = scheduleDayUseCase(date = LocalDate.now())
            scheduleSuccessFlow.value = "Scheduled ${scheduled.size} tasks into free gaps"
            isSchedulingFlow.value = false
        }
    }

    fun clearScheduleMessage() {
        scheduleSuccessFlow.value = null
    }
}
