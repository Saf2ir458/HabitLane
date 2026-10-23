package com.habitlane.app.ui.screens.home

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.habitlane.app.data.local.AppThemeMode
import com.habitlane.app.data.local.DatabaseSeeder
import com.habitlane.app.data.local.HabitLaneDatabase
import com.habitlane.app.data.local.MomentumState
import com.habitlane.app.data.local.UserPreferencesManager
import com.habitlane.app.data.local.entity.CareProtocol
import com.habitlane.app.data.local.entity.FrequencyType
import com.habitlane.app.data.local.entity.Habit
import com.habitlane.app.data.local.entity.HabitLog
import com.habitlane.app.data.local.entity.ProtocolType
import com.habitlane.app.data.local.entity.Routine
import com.habitlane.app.data.local.entity.RoutineStep
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TaskSet
import com.habitlane.app.data.local.entity.TimeBlock
import com.habitlane.app.data.repository.CareRepositoryImpl
import com.habitlane.app.data.repository.TaskRepositoryImpl
import com.habitlane.app.data.repository.TimeBlockRepositoryImpl
import com.habitlane.app.domain.usecase.ScheduleDayUseCase
import com.habitlane.app.service.alarm.AlarmScheduler
import com.habitlane.app.service.calendar.CalendarSyncManager
import com.habitlane.app.ui.components.RoutineItemData
import com.habitlane.app.ui.components.TimelineEntry
import com.habitlane.app.ui.util.SoundManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale

@Immutable
data class CareStatus(
    val protocol: CareProtocol,
    val isCompletedToday: Boolean,
    val dosesTakenToday: Int = 0
)

@Immutable
data class TaskGroupUiModel(
    val id: Long,
    val name: String,
    val count: Int,
    val colorHex: String,
    val isWorkOrStudy: Boolean = false,
    val completedCount: Int = 0,
    val progressPercentage: Int = 0
)

@Immutable
data class HomeUiState(
    val userName: String = "Friend",
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val soundAndHapticsEnabled: Boolean = true,
    val momentum: MomentumState = MomentumState(),
    val selectedDate: LocalDate = LocalDate.now(),
    val completionPercentage: Int = 0,
    val tasksCountText: String = "0/0",
    val habitsCountText: String = "0/0",
    val routinesCountText: String = "0/0",
    val activeRoutines: List<RoutineItemData> = emptyList(),
    val timelineEntries: List<TimelineEntry> = emptyList(),
    val todayTasks: List<TaskItem> = emptyList(),
    val careStatuses: List<CareStatus> = emptyList(),
    val taskGroups: List<TaskGroupUiModel> = emptyList(),
    val outerProgress: Float = 0f,
    val middleProgress: Float = 0f,
    val innerProgress: Float = 0f,
    val outerLabel: String = "All Tasks",
    val middleLabel: String = "Meetings",
    val innerLabel: String = "Trip",
    val isShifting: Boolean = false,
    val isSyncingCalendar: Boolean = false,
    val syncMessage: String? = null,
    val yesterdayUnfinishedTasks: List<TaskItem> = emptyList(),
    val pinnedAllDayBlocks: List<TimeBlock> = emptyList(),
    val isRolloverDismissed: Boolean = false,
    val totalCommittedMinutes: Int = 0,
    val dayCapacityPercent: Float = 0f,
    val dayCapacityHoursText: String = "0.0 hrs planned",
    val dayCapacityStatusText: String = "Healthy day flow",
    val suggestedBacklogCount: Int = 0
) {
    val showRolloverCard: Boolean
        get() = yesterdayUnfinishedTasks.isNotEmpty() && !isRolloverDismissed && selectedDate == LocalDate.now()

    val isOverCapacity: Boolean
        get() = dayCapacityPercent > 100f
}

private data class TimelineResult(
    val entries: List<TimelineEntry>,
    val todayTasks: List<TaskItem>,
    val yesterdayUnfinished: List<TaskItem>,
    val pinnedAllDayBlocks: List<TimeBlock>,
    val totalCommitted: Int,
    val capacityPercent: Float,
    val hoursText: String,
    val statusText: String,
    val excessTasks: Int
)

private data class SubBundle1(
    val timeline: List<TimelineEntry>,
    val todayTasks: List<TaskItem>,
    val habits: List<Pair<Habit, Boolean>>,
    val steps: List<RoutineStep>,
    val yesterdayTasks: List<TaskItem>,
    val pinnedAllDayBlocks: List<TimeBlock>,
    val totalCommittedMinutes: Int,
    val dayCapacityPercent: Float,
    val dayCapacityHoursText: String,
    val dayCapacityStatusText: String,
    val suggestedBacklogCount: Int,
    val selectedDate: LocalDate
)

private data class SubBundle2(
    val routines: List<RoutineItemData>,
    val care: List<CareStatus>,
    val taskGroups: List<TaskGroupUiModel>,
    val isShifting: Boolean,
    val isSyncing: Boolean,
    val syncMessage: String?,
    val isRolloverDismissed: Boolean
)

private data class UserPrefsSnapshot(
    val userName: String,
    val themeMode: AppThemeMode,
    val soundAndHapticsEnabled: Boolean,
    val momentum: MomentumState
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HabitLaneDatabase.getDatabase(application)
    private val userPrefs = UserPreferencesManager.getInstance(application)
    private val soundManager = SoundManager.getInstance(application)
    private val taskRepository = TaskRepositoryImpl(db.taskDao(), db.taskSetDao())
    private val timeBlockRepository = TimeBlockRepositoryImpl(db.timeBlockDao())
    private val careRepository = CareRepositoryImpl(db.careProtocolDao())
    private val scheduleDayUseCase = ScheduleDayUseCase(taskRepository, timeBlockRepository)
    private val calendarSyncManager = CalendarSyncManager(application, timeBlockRepository)
    private val alarmScheduler = AlarmScheduler(application)

    private val prefs = application.getSharedPreferences("habitlane_prefs", Context.MODE_PRIVATE)
    private val KEY_ROLLOVER_DISMISSED_DATE = "key_rollover_dismissed_date"

    private val selectedDateFlow = MutableStateFlow(LocalDate.now())
    private val isShiftingFlow = MutableStateFlow(false)
    private val isSyncingCalendarFlow = MutableStateFlow(false)
    private val syncMessageFlow = MutableStateFlow<String?>(null)
    private val isRolloverDismissedFlow = MutableStateFlow(
        prefs.getString(KEY_ROLLOVER_DISMISSED_DATE, null) == LocalDate.now().toString()
    )

    val uiState: StateFlow<HomeUiState>

    init {
        userPrefs.evaluateDailyStreakAndShields()

        // Seed default groups from reference photo if empty, and sync all calendar events if permission granted
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val sets = db.taskSetDao().getAllTaskSetsFlow().first()
                if (sets.isEmpty()) {
                    db.taskSetDao().insertTaskSet(TaskSet(name = "General", iconName = "list", colorHex = "#2B60E6", isWorkOrStudy = false))
                    db.taskSetDao().insertTaskSet(TaskSet(name = "Meetings", iconName = "people", colorHex = "#FF6433", isWorkOrStudy = true))
                    db.taskSetDao().insertTaskSet(TaskSet(name = "Trip", iconName = "flight", colorHex = "#14B8A6", isWorkOrStudy = false))
                }
            } catch (_: Exception) {}

            if (calendarSyncManager.hasCalendarPermission()) {
                calendarSyncManager.syncAllCalendarEvents()
            }
        }

        val tasksFlow = taskRepository.getAllTasksFlow()
        val allBlocksFlow = db.timeBlockDao().getAllTimeBlocksFlow()
        val protocolsFlow = careRepository.getAllProtocolsFlow()
        val routineStepsFlow = db.routineStepDao().getAllStepsFlow()
        val allHabitsFlow = db.habitDao().getAllHabitsFlow()
        val allHabitLogsFlow = db.habitLogDao().getAllLogsFlow()
        val allSetsFlow = db.taskSetDao().getAllTaskSetsFlow()

        val routinesWithStepsFlow = combine(
            db.routineDao().getAllRoutinesFlow(),
            routineStepsFlow
        ) { routinesList, allSteps ->
            routinesList.map { routine ->
                val steps = allSteps.filter { it.routineId == routine.id }
                val completed = steps.count { it.isCompleted }
                val total = steps.size
                val durationMinutes = steps.sumOf { it.durationMinutes }
                val durationText = if (durationMinutes > 0) "$durationMinutes min" else "15 min"
                RoutineItemData(
                    id = routine.id.toString(),
                    title = routine.title,
                    category = routine.category,
                    completedSteps = completed,
                    totalSteps = total,
                    durationText = durationText,
                    iconType = routine.iconName,
                    accentColorHex = routine.colorHex,
                    routineIdLong = routine.id
                )
            }
        }

        val habitsWithLogsFlow = combine(
            selectedDateFlow,
            allHabitsFlow,
            allHabitLogsFlow
        ) { date, habitsList, allLogs ->
            val zoneId = ZoneId.systemDefault()
            val startOfDay = LocalDateTime.of(date, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
            val endOfDay = LocalDateTime.of(date, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()
            val completedHabitIds = allLogs
                .filter { it.completedDate in startOfDay..endOfDay }
                .map { it.habitId }
                .toSet()
            habitsList.map { habit ->
                habit to (habit.id in completedHabitIds)
            }
        }

        val timelineWithCapacityFlow = combine(
            selectedDateFlow,
            tasksFlow,
            allBlocksFlow,
            routinesWithStepsFlow,
            habitsWithLogsFlow
        ) { date, allTasks, allBlocks, routinesList, habitsList ->
            val zoneId = ZoneId.systemDefault()
            val startOfDay = LocalDateTime.of(date, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
            val endOfDay = LocalDateTime.of(date, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()
            val isToday = date == LocalDate.now()

            val yesterdayUnfinished = if (isToday) {
                allTasks.filter { task ->
                    !task.isCompleted && task.scheduledTime != null && task.scheduledTime < startOfDay
                }
            } else emptyList()

            val targetDayTasks = allTasks.filter { task ->
                if (isToday) {
                    task.scheduledTime == null || (task.scheduledTime >= startOfDay && task.scheduledTime <= endOfDay)
                } else {
                    task.scheduledTime != null && task.scheduledTime >= startOfDay && task.scheduledTime <= endOfDay
                }
            }

            val dayBlocks = allBlocks.filter { block ->
                block.startTimestamp <= endOfDay && block.endTimestamp >= startOfDay
            }

            val (pinnedAllDayBlocks, normalBlocks) = dayBlocks.partition { block ->
                val durationMinutes = (block.endTimestamp - block.startTimestamp) / 60_000L
                val hasTbd = block.title.contains("Time TBD", ignoreCase = true) || block.title.contains("TBD", ignoreCase = true)
                val hasAllDay = block.title.contains("All-Day", ignoreCase = true) || block.title.contains("All Day", ignoreCase = true)
                durationMinutes >= 240L || hasTbd || hasAllDay
            }

            val entries = mutableListOf<TimelineEntry>()
            normalBlocks.forEach { entries.add(TimelineEntry.BlockEntry(it)) }
            targetDayTasks.forEach { entries.add(TimelineEntry.TaskEntry(it)) }

            routinesList.forEach { routine ->
                val timeMillis = when {
                    routine.category.contains("morning", ignoreCase = true) || routine.title.contains("morning", ignoreCase = true) ->
                        startOfDay + 8 * 3600_000L
                    routine.category.contains("night", ignoreCase = true) || routine.title.contains("night", ignoreCase = true) || routine.title.contains("evening", ignoreCase = true) ->
                        startOfDay + 21 * 3600_000L + 30 * 60_000L
                    routine.category.contains("workout", ignoreCase = true) || routine.title.contains("gym", ignoreCase = true) || routine.title.contains("workout", ignoreCase = true) ->
                        startOfDay + 16 * 3600_000L
                    routine.category.contains("study", ignoreCase = true) || routine.title.contains("study", ignoreCase = true) ->
                        startOfDay + 14 * 3600_000L
                    else -> startOfDay + 10 * 3600_000L
                }
                entries.add(TimelineEntry.RoutineEntry(routine, timeMillis))
            }

            habitsList.forEachIndexed { index, (habit, isCompleted) ->
                val habitTime = startOfDay + 8 * 3600_000L + (15 + index * 15) * 60_000L
                entries.add(TimelineEntry.HabitEntry(habit, isCompleted, habitTime))
            }

            val sortedEntries = entries.sortedWith(
                compareBy<TimelineEntry> { it.timestamp == 0L }
                    .thenBy { it.timestamp }
            )

            val eligibleBlocks = dayBlocks.filter { block ->
                val durationMinutes = ((block.endTimestamp - block.startTimestamp) / (60 * 1000L)).toInt()
                val isTbd = block.title.contains("Time TBD", ignoreCase = true) || block.title.contains("TBD", ignoreCase = true)
                val isAllDayOrLong = durationMinutes >= 240 || block.title.contains("All-Day", ignoreCase = true) || block.title.contains("All Day", ignoreCase = true)
                if (!block.isLocalOnly) {
                    !isTbd && !isAllDayOrLong && durationMinutes < 240
                } else {
                    !isTbd && durationMinutes < 240
                }
            }
            val blockMinutes = eligibleBlocks.sumOf { ((it.endTimestamp - it.startTimestamp) / (60 * 1000L)).toInt() }
            val taskMinutes = targetDayTasks.sumOf { it.durationMinutes }
            val totalCommitted = blockMinutes + taskMinutes
            val totalHours = totalCommitted / 60f
            val dailyBudgetMinutes = 840
            val capacityPercent = (totalCommitted.toFloat() / dailyBudgetMinutes.toFloat()) * 100f
            val hoursText = String.format(Locale.US, "%.1f hrs planned", totalHours)

            val (statusText, excessTasks) = when {
                totalHours < 8.0f -> "Healthy day flow" to 0
                capacityPercent > 100f -> {
                    val excess = maxOf(1, (totalCommitted - dailyBudgetMinutes) / 45)
                    "Day at ${capacityPercent.toInt()}% capacity" to excess
                }
                capacityPercent >= 85f -> "Day at ${capacityPercent.toInt()}% capacity" to 0
                else -> "Healthy day flow" to 0
            }

            TimelineResult(
                entries = sortedEntries,
                todayTasks = targetDayTasks,
                yesterdayUnfinished = yesterdayUnfinished,
                pinnedAllDayBlocks = pinnedAllDayBlocks,
                totalCommitted = totalCommitted,
                capacityPercent = capacityPercent,
                hoursText = hoursText,
                statusText = statusText,
                excessTasks = excessTasks
            )
        }

        val careStatusFlow = combine(
            selectedDateFlow,
            protocolsFlow
        ) { date, protocols ->
            val zoneId = ZoneId.systemDefault()
            val startOfDay = LocalDateTime.of(date, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
            val endOfDay = LocalDateTime.of(date, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()
            val logs = db.careProtocolDao().getLogsForDateFlow(startOfDay, endOfDay).first()
            val countsByProtocol = logs.groupingBy { it.protocolId }.eachCount()
            protocols.map { protocol ->
                val taken = countsByProtocol[protocol.id] ?: 0
                val target = protocol.timesPerDay.coerceAtLeast(1)
                CareStatus(
                    protocol = protocol,
                    isCompletedToday = taken >= target,
                    dosesTakenToday = taken
                )
            }
        }

        val taskGroupsFlow = combine(allSetsFlow, tasksFlow) { sets, allTasks ->
            sets.map { set ->
                val groupTasks = allTasks.filter { it.taskSetId == set.id }
                val totalCount = groupTasks.size
                val completedCount = groupTasks.count { it.isCompleted }
                val progress = if (totalCount > 0) (completedCount * 100) / totalCount else 0
                TaskGroupUiModel(
                    id = set.id,
                    name = set.name,
                    count = totalCount,
                    colorHex = set.colorHex,
                    isWorkOrStudy = set.isWorkOrStudy,
                    completedCount = completedCount,
                    progressPercentage = progress
                )
            }
        }

        val subBundle1 = combine(timelineWithCapacityFlow, habitsWithLogsFlow, routineStepsFlow, selectedDateFlow) { res, habits, steps, date ->
            SubBundle1(
                timeline = res.entries,
                todayTasks = res.todayTasks,
                habits = habits,
                steps = steps,
                yesterdayTasks = res.yesterdayUnfinished,
                pinnedAllDayBlocks = res.pinnedAllDayBlocks,
                totalCommittedMinutes = res.totalCommitted,
                dayCapacityPercent = res.capacityPercent,
                dayCapacityHoursText = res.hoursText,
                dayCapacityStatusText = res.statusText,
                suggestedBacklogCount = res.excessTasks,
                selectedDate = date
            )
        }

        val syncAndShiftFlow = combine(
            isShiftingFlow,
            isSyncingCalendarFlow,
            syncMessageFlow
        ) { shifting, syncing, message ->
            Triple(shifting, syncing, message)
        }

        val subBundle2 = combine(
            routinesWithStepsFlow,
            careStatusFlow,
            taskGroupsFlow,
            syncAndShiftFlow
        ) { routines, care, groups, (shifting, syncing, message) ->
            SubBundle2(
                routines = routines,
                care = care,
                taskGroups = groups,
                isShifting = shifting,
                isSyncing = syncing,
                syncMessage = message,
                isRolloverDismissed = isRolloverDismissedFlow.value
            )
        }

        val prefsFlow = combine(
            userPrefs.userName,
            userPrefs.themeMode,
            userPrefs.soundAndHapticsEnabled,
            userPrefs.momentumState
        ) { name, theme, sound, momentum ->
            UserPrefsSnapshot(name, theme, sound, momentum)
        }

        uiState = combine(subBundle1, subBundle2, isRolloverDismissedFlow, prefsFlow) { b1, b2, rolloverDismissed, userSnapshot ->
            val tasks = b1.todayTasks
            val completedTasks = tasks.count { it.isCompleted }
            val totalTasks = tasks.size

            val completedHabits = b1.habits.count { it.second }
            val totalHabits = b1.habits.size

            val completedRoutineSteps = b1.steps.count { it.isCompleted }
            val totalRoutineSteps = b1.steps.size

            val totalItems = totalTasks + totalHabits + totalRoutineSteps
            val completedItems = completedTasks + completedHabits + completedRoutineSteps

            val calculatedPercentage = if (totalItems > 0) {
                ((completedItems.toFloat() / totalItems.toFloat()) * 100).toInt()
            } else 0

            // Multi-ring concentric chart metrics matching the reference photo
            val outerProgress = if (totalTasks > 0) completedTasks.toFloat() / totalTasks.toFloat() else (if (totalItems > 0) completedItems.toFloat() / totalItems.toFloat() else 0.70f)
            val g1 = b2.taskGroups.getOrNull(1) // Meetings
            val g2 = b2.taskGroups.getOrNull(2) // Trip
            val middleProgress = if (g1 != null && g1.count > 0) g1.completedCount.toFloat() / g1.count.toFloat() else 0.40f
            val innerProgress = if (g2 != null && g2.count > 0) g2.completedCount.toFloat() / g2.count.toFloat() else 0.80f

            val middleLabel = g1?.name ?: "Meetings"
            val innerLabel = g2?.name ?: "Trip"

            HomeUiState(
                userName = userSnapshot.userName,
                themeMode = userSnapshot.themeMode,
                soundAndHapticsEnabled = userSnapshot.soundAndHapticsEnabled,
                momentum = userSnapshot.momentum,
                selectedDate = b1.selectedDate,
                completionPercentage = calculatedPercentage,
                tasksCountText = "$completedTasks/$totalTasks",
                habitsCountText = "$completedHabits/$totalHabits",
                routinesCountText = "$completedRoutineSteps/$totalRoutineSteps",
                activeRoutines = b2.routines,
                timelineEntries = b1.timeline,
                todayTasks = b1.todayTasks,
                careStatuses = b2.care,
                taskGroups = b2.taskGroups,
                outerProgress = outerProgress,
                middleProgress = middleProgress,
                innerProgress = innerProgress,
                outerLabel = "All Tasks",
                middleLabel = middleLabel,
                innerLabel = innerLabel,
                isShifting = b2.isShifting,
                isSyncingCalendar = b2.isSyncing,
                syncMessage = b2.syncMessage,
                yesterdayUnfinishedTasks = b1.yesterdayTasks,
                pinnedAllDayBlocks = b1.pinnedAllDayBlocks,
                isRolloverDismissed = rolloverDismissed,
                totalCommittedMinutes = b1.totalCommittedMinutes,
                dayCapacityPercent = b1.dayCapacityPercent,
                dayCapacityHoursText = b1.dayCapacityHoursText,
                dayCapacityStatusText = b1.dayCapacityStatusText,
                suggestedBacklogCount = b1.suggestedBacklogCount
            )
        }.flowOn(Dispatchers.Default).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HomeUiState()
        )

        viewModelScope.launch(Dispatchers.IO) {
            scheduleDayUseCase(date = LocalDate.now())
            try {
                db.careProtocolDao().getProtocolById(1L)?.let {
                    if (!it.timeOfDay.isNullOrBlank()) {
                        alarmScheduler.scheduleCareProtocolAlarm(it)
                    }
                }
            } catch (_: Exception) {}
        }
    }

    fun selectDate(date: LocalDate) {
        selectedDateFlow.value = date
        viewModelScope.launch {
            scheduleDayUseCase(date = date)
        }
    }

    fun selectToday() {
        selectDate(LocalDate.now())
    }

    fun selectTomorrow() {
        selectDate(LocalDate.now().plusDays(1))
    }

    fun nextDay() {
        selectDate(selectedDateFlow.value.plusDays(1))
    }

    fun previousDay() {
        selectDate(selectedDateFlow.value.minusDays(1))
    }

    fun createGroup(name: String, colorHex: String = "#2B60E6") {
        viewModelScope.launch {
            db.taskSetDao().insertTaskSet(
                TaskSet(
                    name = name.trim(),
                    iconName = "list",
                    colorHex = colorHex,
                    isWorkOrStudy = false
                )
            )
            syncMessageFlow.value = "Created group \"$name\""
        }
    }

    fun updateUserName(newName: String) {
        userPrefs.setUserName(newName)
    }

    fun updateThemeMode(mode: AppThemeMode) {
        userPrefs.setThemeMode(mode)
    }

    fun updateSoundAndHaptics(enabled: Boolean) {
        userPrefs.setSoundAndHapticsEnabled(enabled)
        soundManager.setSoundEnabled(enabled)
    }

    fun wipeAllData() {
        viewModelScope.launch {
            DatabaseSeeder.wipeAllData(db)
            userPrefs.resetGamificationData()
            syncMessageFlow.value = "All data wiped. Clean slate restored."
        }
    }

    fun seedDefaultData() {
        viewModelScope.launch {
            DatabaseSeeder.seedMorningAndNightTemplates(db)
            scheduleDayUseCase(date = selectedDateFlow.value)
            syncMessageFlow.value = "Morning & Night Routine templates added."
        }
    }

    fun lockInMorningTopThree(taskIds: Set<Long>) {
        val earned = userPrefs.lockInMorningTopThree(taskIds)
        if (earned > 0) {
            syncMessageFlow.value = "Top-${taskIds.size} Focus locked in! +$earned XP earned"
        } else {
            syncMessageFlow.value = "Top-${taskIds.size} Focus updated for today"
        }
    }

    fun completeEveningReview(mood: String, rolloverUnfinishedToTomorrow: Boolean) {
        viewModelScope.launch {
            if (rolloverUnfinishedToTomorrow) {
                val unfinished = uiState.value.todayTasks.filter { !it.isCompleted }
                if (unfinished.isNotEmpty()) {
                    val tomorrowNineAm = LocalDateTime.of(LocalDate.now().plusDays(1), LocalTime.of(9, 0))
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()
                    unfinished.forEach { task ->
                        taskRepository.updateTask(task.copy(scheduledTime = tomorrowNineAm))
                    }
                }
            }
            val earned = userPrefs.completeEveningReview(mood)
            if (earned > 0) {
                syncMessageFlow.value = "Evening Wind-Down complete! +$earned XP • Streak safe"
            } else {
                syncMessageFlow.value = "Evening reflection updated"
            }
        }
    }

    fun dismissShieldNotice() {
        userPrefs.clearShieldNotice()
    }

    fun toggleTask(task: TaskItem) {
        viewModelScope.launch {
            val markingDone = !task.isCompleted
            val updated = task.copy(isCompleted = markingDone)
            taskRepository.updateTask(updated)
            if (markingDone) {
                val basePoints = if (task.priority == 1) 25 else 15
                val earned = userPrefs.awardXp(basePoints)
                val completedIds = uiState.value.todayTasks
                    .filter { it.isCompleted || it.id == task.id }
                    .map { it.id }
                    .toSet()
                val top3Bonus = userPrefs.checkAndAwardTopThreeCompletionBonus(completedIds)
                if (top3Bonus > 0) {
                    if (uiState.value.soundAndHapticsEnabled) {
                        soundManager.playCompleteChime()
                    }
                    syncMessageFlow.value = "★ All Top-3 Focus tasks crushed! +${earned + top3Bonus} XP!"
                }
            }
        }
    }

    fun toggleTask(taskId: Long) {
        viewModelScope.launch {
            val task = taskRepository.getTaskById(taskId) ?: return@launch
            toggleTask(task)
        }
    }

    fun updateTask(updatedTask: TaskItem) {
        viewModelScope.launch {
            taskRepository.updateTask(updatedTask)
            val date = updatedTask.scheduledTime?.let {
                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
            } ?: selectedDateFlow.value
            scheduleDayUseCase(date = date)
        }
    }

    fun deleteTask(task: TaskItem) {
        viewModelScope.launch {
            taskRepository.deleteTask(task)
            scheduleDayUseCase(date = selectedDateFlow.value)
        }
    }

    fun restoreTask(task: TaskItem) {
        viewModelScope.launch {
            taskRepository.insertTask(task)
            scheduleDayUseCase(date = selectedDateFlow.value)
        }
    }

    fun toggleHabit(habit: Habit) {
        viewModelScope.launch {
            val date = selectedDateFlow.value
            val zoneId = ZoneId.systemDefault()
            val startOfDay = LocalDateTime.of(date, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
            val endOfDay = LocalDateTime.of(date, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()
            val existing = db.habitLogDao().getLogForHabitOnDate(habit.id, startOfDay, endOfDay)
            if (existing != null) {
                db.habitLogDao().deleteLogForDate(habit.id, startOfDay, endOfDay)
                val newStreak = (habit.streakCount - 1).coerceAtLeast(0)
                db.habitDao().updateHabit(habit.copy(streakCount = newStreak))
            } else {
                db.habitLogDao().insertLog(HabitLog(habitId = habit.id, completedDate = startOfDay))
                val newStreak = habit.streakCount + 1
                val newBest = maxOf(habit.bestStreak, newStreak)
                db.habitDao().updateHabit(habit.copy(streakCount = newStreak, bestStreak = newBest))
                userPrefs.awardXp(20)
            }
        }
    }

    fun updateHabit(updatedHabit: Habit) {
        viewModelScope.launch {
            db.habitDao().updateHabit(updatedHabit)
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            db.habitLogDao().deleteLogsForHabit(habit.id)
            db.habitDao().deleteHabitById(habit.id)
        }
    }

    fun restoreHabit(habit: Habit) {
        viewModelScope.launch {
            db.habitDao().insertHabit(habit)
        }
    }

    fun deleteRoutine(routineId: Long) {
        viewModelScope.launch {
            db.routineStepDao().deleteStepsForRoutine(routineId)
            db.routineDao().deleteRoutineById(routineId)
        }
    }

    fun toggleCare(protocolId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val protocol = careRepository.getProtocolById(protocolId) ?: return@launch
            val date = selectedDateFlow.value
            val zoneId = ZoneId.systemDefault()
            val startOfDay = LocalDateTime.of(date, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
            val endOfDay = LocalDateTime.of(date, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()
            val status = uiState.value.careStatuses.firstOrNull { it.protocol.id == protocolId }
            val currentTaken = status?.dosesTakenToday ?: 0
            val targetDoses = protocol.timesPerDay.coerceAtLeast(1)

            if (currentTaken < targetDoses) {
                careRepository.logCareCompletion(protocolId, System.currentTimeMillis())
                userPrefs.awardXp(15)
                syncMessageFlow.value = if (targetDoses > 1) {
                    "${protocol.title}: Dose ${currentTaken + 1}/$targetDoses logged (+15 XP)"
                } else {
                    "${protocol.title} marked taken (+15 XP)"
                }
            } else {
                careRepository.deleteLogForDate(protocolId, startOfDay, endOfDay)
            }
        }
    }

    fun addMedication(
        name: String,
        dosage: String,
        frequencyType: FrequencyType,
        timesPerDay: Int,
        doseTimes: List<String>,
        intervalDays: Int?,
        guidance: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val normalizedTimes = if (doseTimes.isNotEmpty()) doseTimes else listOf("08:00")
            val protocol = CareProtocol(
                title = name.trim(),
                dosage = dosage.trim().ifBlank { null },
                protocolType = ProtocolType.MEDICATION,
                frequencyType = frequencyType,
                timesPerDay = timesPerDay.coerceIn(1, 4),
                doseTimes = normalizedTimes,
                intervalDays = intervalDays,
                guidance = guidance,
                timeOfDay = normalizedTimes.firstOrNull(),
                dosageOrInstructions = listOfNotNull(
                    dosage.trim().takeIf { it.isNotBlank() },
                    guidance.takeIf { it.isNotBlank() }
                ).joinToString(" • ")
            )
            val newId = careRepository.insertProtocol(protocol)
            val savedProtocol = protocol.copy(id = newId)
            try {
                alarmScheduler.scheduleCareProtocolAlarm(savedProtocol)
            } catch (_: Exception) {}
            syncMessageFlow.value = "Added ${protocol.title} (${normalizedTimes.joinToString(", ")})"
        }
    }

    fun deleteMedication(protocolId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val protocol = careRepository.getProtocolById(protocolId) ?: return@launch
            try {
                alarmScheduler.cancelCareProtocolAlarm(protocolId)
            } catch (_: Exception) {}
            careRepository.deleteProtocol(protocol)
            syncMessageFlow.value = "Removed ${protocol.title}"
        }
    }

    fun rollYesterdayTasksIntoToday() {
        viewModelScope.launch {
            val yesterdayTasks = uiState.value.yesterdayUnfinishedTasks
            if (yesterdayTasks.isEmpty()) return@launch

            val today = LocalDate.now()
            val zoneId = ZoneId.systemDefault()
            val defaultTime = LocalDateTime.of(today, LocalTime.of(9, 0)).atZone(zoneId).toInstant().toEpochMilli()
            yesterdayTasks.forEach { task ->
                taskRepository.updateTask(task.copy(scheduledTime = defaultTime))
            }
            scheduleDayUseCase(date = today)
            dismissRolloverCard()
            syncMessageFlow.value = "Rolled ${yesterdayTasks.size} tasks into today. Let's do this!"
        }
    }

    fun moveYesterdayTasksToBacklog() {
        viewModelScope.launch {
            val yesterdayTasks = uiState.value.yesterdayUnfinishedTasks
            if (yesterdayTasks.isEmpty()) return@launch

            yesterdayTasks.forEach { task ->
                taskRepository.updateTask(task.copy(scheduledTime = null))
            }
            dismissRolloverCard()
            syncMessageFlow.value = "Moved to backlog. Today is a fresh canvas."
        }
    }

    fun dismissRolloverCard() {
        val todayStr = LocalDate.now().toString()
        prefs.edit().putString(KEY_ROLLOVER_DISMISSED_DATE, todayStr).apply()
        isRolloverDismissedFlow.value = true
    }

    fun shiftDay(minutes: Int = 30) {
        viewModelScope.launch {
            isShiftingFlow.value = true
            scheduleDayUseCase.shiftRemainingDay(shiftMinutes = minutes)
            isShiftingFlow.value = false
            syncMessageFlow.value = "Schedule shifted. Breathe easy."
        }
    }

    fun shiftTasksByMinutes(minutes: Int) {
        shiftDay(minutes)
    }

    fun syncCalendar() {
        syncGoogleCalendar()
    }

    fun syncGoogleCalendar() {
        viewModelScope.launch {
            isSyncingCalendarFlow.value = true
            syncMessageFlow.value = "Syncing all calendar events..."
            val result = calendarSyncManager.syncAllCalendarEvents()
            isSyncingCalendarFlow.value = false
            syncMessageFlow.value = if (result.isSuccess) {
                "Synced ${result.getOrNull() ?: 0} events across your entire calendar!"
            } else {
                result.exceptionOrNull()?.message ?: "Calendar sync unavailable"
            }
        }
    }

    fun clearSyncMessage() {
        syncMessageFlow.value = null
    }

    /**
     * Add a task for ANY day or time!
     */
    fun quickAddTask(
        title: String,
        durationMinutes: Int = 30,
        priority: Int = 2,
        date: LocalDate = selectedDateFlow.value,
        hour: Int? = null,
        minute: Int? = null,
        taskSetId: Long? = null,
        notes: String? = null
    ) {
        viewModelScope.launch {
            val targetHour = hour ?: 9
            val targetMin = minute ?: 0
            val scheduledMillis = LocalDateTime.of(date, LocalTime.of(targetHour, targetMin))
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
            taskRepository.insertTask(
                TaskItem(
                    title = title.trim(),
                    durationMinutes = durationMinutes,
                    priority = priority,
                    scheduledTime = scheduledMillis,
                    taskSetId = taskSetId,
                    notes = notes,
                    isCompleted = false
                )
            )
            scheduleDayUseCase(date = date)
        }
    }

    /**
     * Add a time block for ANY day or time!
     */
    fun addTimeBlock(
        title: String,
        startHour: Int,
        startMinute: Int,
        durationMinutes: Int,
        colorHex: String,
        category: String = "Personal",
        date: LocalDate = selectedDateFlow.value
    ) {
        viewModelScope.launch {
            val zoneId = ZoneId.systemDefault()
            val startTime = LocalDateTime.of(date, LocalTime.of(startHour, startMinute)).atZone(zoneId).toInstant().toEpochMilli()
            val endTime = startTime + (durationMinutes * 60 * 1000L)

            timeBlockRepository.insertTimeBlock(
                TimeBlock(
                    title = title.trim(),
                    startTimestamp = startTime,
                    endTimestamp = endTime,
                    isLocalOnly = true,
                    colorHex = colorHex,
                    category = category
                )
            )
            scheduleDayUseCase(date = date)
        }
    }

    fun updateTimeBlock(updatedBlock: TimeBlock) {
        viewModelScope.launch {
            db.timeBlockDao().updateTimeBlock(updatedBlock)
            val date = Instant.ofEpochMilli(updatedBlock.startTimestamp).atZone(ZoneId.systemDefault()).toLocalDate()
            scheduleDayUseCase(date = date)
        }
    }

    fun deleteTimeBlock(timeBlock: TimeBlock) {
        viewModelScope.launch {
            timeBlockRepository.deleteTimeBlock(timeBlock)
            scheduleDayUseCase(date = selectedDateFlow.value)
        }
    }

    fun restoreTimeBlock(timeBlock: TimeBlock) {
        viewModelScope.launch {
            timeBlockRepository.insertTimeBlock(timeBlock)
            scheduleDayUseCase(date = selectedDateFlow.value)
        }
    }

    fun deleteTimeBlockById(id: Long) {
        viewModelScope.launch {
            timeBlockRepository.deleteTimeBlockById(id)
            scheduleDayUseCase(date = selectedDateFlow.value)
        }
    }

    fun createNewRoutine(
        title: String,
        category: String,
        iconName: String,
        colorHex: String,
        steps: List<Pair<String, Int>>
    ) {
        viewModelScope.launch {
            val routineId = db.routineDao().insertRoutine(
                Routine(
                    title = title.trim(),
                    iconName = iconName,
                    colorHex = colorHex,
                    category = category
                )
            )
            steps.forEachIndexed { index, (stepTitle, duration) ->
                db.routineStepDao().insertStep(
                    RoutineStep(
                        routineId = routineId,
                        title = stepTitle.trim(),
                        durationMinutes = duration,
                        orderIndex = index,
                        isCompleted = false
                    )
                )
            }
        }
    }
}
