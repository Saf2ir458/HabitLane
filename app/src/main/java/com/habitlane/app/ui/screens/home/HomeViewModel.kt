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
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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
        get() = yesterdayUnfinishedTasks.isNotEmpty() && !isRolloverDismissed

    val isOverCapacity: Boolean
        get() = dayCapacityPercent > 100f
}

private data class TimelineResult(
    val selectedDate: LocalDate,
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
    val selectedDate: LocalDate,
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
    val suggestedBacklogCount: Int
)

private data class SubBundle2(
    val routines: List<RoutineItemData>,
    val care: List<CareStatus>,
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

@OptIn( kotlinx.coroutines.ExperimentalCoroutinesApi::class)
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
        val zoneId = ZoneId.systemDefault()

        val tasksFlow = taskRepository.getAllTasksFlow()
        val blocksFlow = selectedDateFlow.flatMapLatest { date ->
            val start = LocalDateTime.of(date, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
            val end = LocalDateTime.of(date, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()
            timeBlockRepository.getTimeBlocksInRangeFlow(start, end)
        }
        val protocolsFlow = careRepository.getAllProtocolsFlow()
        val routineStepsFlow = db.routineStepDao().getAllStepsFlow()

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

        val habitsWithLogsFlow = selectedDateFlow.flatMapLatest { date ->
            val start = LocalDateTime.of(date, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
            val end = LocalDateTime.of(date, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()
            combine(
                db.habitDao().getAllHabitsFlow(),
                db.habitLogDao().getLogsForDateFlow(start, end)
            ) { habitsList, todayLogs ->
                val completedHabitIds = todayLogs.map { it.habitId }.toSet()
                habitsList.map { habit ->
                    habit to (habit.id in completedHabitIds)
                }
            }
        }

        val timelineWithCapacityFlow = combine(
            selectedDateFlow,
            tasksFlow,
            blocksFlow,
            routinesWithStepsFlow,
            habitsWithLogsFlow
        ) { activeDate, allTasks, blocks, routinesList, habitsList ->
            val startOfDay = LocalDateTime.of(activeDate, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
            val endOfDay = LocalDateTime.of(activeDate, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()
            val realTodayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()

            val yesterdayUnfinished = allTasks.filter { task ->
                !task.isCompleted && task.scheduledTime != null && task.scheduledTime < realTodayStart
            }

            val isRealToday = activeDate == LocalDate.now()
            val todayTasks = allTasks.filter { task ->
                (isRealToday && task.scheduledTime == null) ||
                    (task.scheduledTime != null && task.scheduledTime in startOfDay..endOfDay)
            }

            val (pinnedAllDayBlocks, normalBlocks) = blocks.partition { block ->
                val durationMinutes = (block.endTimestamp - block.startTimestamp) / 60_000L
                val hasTbd = block.title.contains("Time TBD", ignoreCase = true) || block.title.contains("TBD", ignoreCase = true)
                val hasAllDay = block.title.contains("All-Day", ignoreCase = true) || block.title.contains("All Day", ignoreCase = true)
                durationMinutes >= 240L || hasTbd || hasAllDay
            }

            val entries = mutableListOf<TimelineEntry>()
            normalBlocks.forEach { entries.add(TimelineEntry.BlockEntry(it)) }
            todayTasks.forEach { entries.add(TimelineEntry.TaskEntry(it)) }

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

            val eligibleBlocks = blocks.filter { block ->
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
            val taskMinutes = todayTasks.sumOf { it.durationMinutes }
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
                selectedDate = activeDate,
                entries = sortedEntries,
                todayTasks = todayTasks,
                yesterdayUnfinished = yesterdayUnfinished,
                pinnedAllDayBlocks = pinnedAllDayBlocks,
                totalCommitted = totalCommitted,
                capacityPercent = capacityPercent,
                hoursText = hoursText,
                statusText = statusText,
                excessTasks = excessTasks
            )
        }

        val careStatusFlow = selectedDateFlow.flatMapLatest { date ->
            val start = LocalDateTime.of(date, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
            val end = LocalDateTime.of(date, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()
            combine(
                protocolsFlow,
                db.careProtocolDao().getLogsForDateFlow(start, end)
            ) { protocols, todayCareLogs ->
                val countsByProtocol = todayCareLogs.groupingBy { it.protocolId }.eachCount()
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
        }

        val subBundle1 = combine(timelineWithCapacityFlow, habitsWithLogsFlow, routineStepsFlow) { res, habits, steps ->
            SubBundle1(
                selectedDate = res.selectedDate,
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
                suggestedBacklogCount = res.excessTasks
            )
        }

        val subBundle2 = combine(
            routinesWithStepsFlow,
            careStatusFlow,
            isShiftingFlow,
            isSyncingCalendarFlow,
            syncMessageFlow
        ) { routines, care, shifting, syncing, message ->
            SubBundle2(
                routines = routines,
                care = care,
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
            initialValue = HomeUiState(
                userName = userPrefs.userName.value,
                themeMode = userPrefs.themeMode.value,
                soundAndHapticsEnabled = userPrefs.soundAndHapticsEnabled.value,
                momentum = userPrefs.momentumState.value
            )
        )

        viewModelScope.launch(Dispatchers.IO) {
            scheduleDayUseCase(date = LocalDate.now())
            try {
                db.careProtocolDao().getProtocolById(1L)?.let {
                    if (!it.timeOfDay.isNullOrBlank()) {
                        alarmScheduler.scheduleCareProtocolAlarm(it)
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    fun selectDate(date: LocalDate) {
        selectedDateFlow.value = date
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

    fun logout() {
        userPrefs.logout()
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
            scheduleDayUseCase(date = LocalDate.now())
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
        viewModelScope.launch(Dispatchers.IO) {
            val markingDone = !task.isCompleted
            val updated = task.copy(isCompleted = markingDone)
            taskRepository.updateTask(updated)
            if (markingDone) {
                val basePoints = when (task.priority) {
                    3 -> 30
                    2 -> 20
                    else -> 15
                }
                val earned = userPrefs.awardXp(
                    basePoints = basePoints,
                    sourceTitle = task.title,
                    triggerCelebration = true
                )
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
        viewModelScope.launch(Dispatchers.IO) {
            val task = taskRepository.getTaskById(taskId) ?: return@launch
            toggleTask(task)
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

    fun toggleHabit(habit: Habit) {
        viewModelScope.launch(Dispatchers.IO) {
            val today = LocalDate.now()
            val zoneId = ZoneId.systemDefault()
            val startOfDay = LocalDateTime.of(today, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
            val endOfDay = LocalDateTime.of(today, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()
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
                userPrefs.awardXp(
                    basePoints = 20,
                    sourceTitle = "Habit: ${habit.title}",
                    triggerCelebration = true
                )
            }
        }
    }

    fun updateHabit(updatedHabit: Habit) {
        viewModelScope.launch(Dispatchers.IO) {
            db.habitDao().updateHabit(updatedHabit)
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch(Dispatchers.IO) {
            db.habitLogDao().deleteLogsForHabit(habit.id)
            db.habitDao().deleteHabitById(habit.id)
        }
    }

    fun restoreHabit(habit: Habit) {
        viewModelScope.launch(Dispatchers.IO) {
            db.habitDao().insertHabit(habit)
        }
    }

    fun deleteRoutine(routineId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            db.routineStepDao().deleteStepsForRoutine(routineId)
            db.routineDao().deleteRoutineById(routineId)
        }
    }

    fun toggleCare(protocolId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val protocol = careRepository.getProtocolById(protocolId) ?: return@launch
            val today = LocalDate.now()
            val zoneId = ZoneId.systemDefault()
            val startOfDay = LocalDateTime.of(today, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
            val endOfDay = LocalDateTime.of(today, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()
            val status = uiState.value.careStatuses.firstOrNull { it.protocol.id == protocolId }
            val currentTaken = status?.dosesTakenToday ?: 0
            val targetDoses = protocol.timesPerDay.coerceAtLeast(1)

            if (currentTaken < targetDoses) {
                careRepository.logCareCompletion(protocolId, System.currentTimeMillis())
                val earnedXp = userPrefs.awardXp(
                    basePoints = 15,
                    sourceTitle = protocol.title,
                    triggerCelebration = true
                )
                syncMessageFlow.value = if (targetDoses > 1) {
                    "${protocol.title}: Dose ${currentTaken + 1}/$targetDoses logged (+$earnedXp XP)"
                } else {
                    "${protocol.title} marked taken (+$earnedXp XP)"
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
            } catch (_: Exception) {
            }
            syncMessageFlow.value = "Added ${protocol.title} (${normalizedTimes.joinToString(", ")})"
        }
    }

    fun deleteMedication(protocolId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val protocol = careRepository.getProtocolById(protocolId) ?: return@launch
            try {
                alarmScheduler.cancelCareProtocolAlarm(protocolId)
            } catch (_: Exception) {
            }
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
            syncMessageFlow.value = "Syncing Google Calendar..."
            val result = calendarSyncManager.syncTodayEvents()
            isSyncingCalendarFlow.value = false
            syncMessageFlow.value = if (result.isSuccess) {
                "Synced ${result.getOrNull() ?: 0} external calendar events"
            } else {
                result.exceptionOrNull()?.message ?: "Calendar sync unavailable"
            }
        }
    }

    fun clearSyncMessage() {
        syncMessageFlow.value = null
    }

    fun quickAddTask(title: String, durationMinutes: Int, priority: Int = 2) {
        viewModelScope.launch {
            val activeDate = selectedDateFlow.value
            val targetNineAm = LocalDateTime.of(activeDate, LocalTime.of(9, 0))
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
            taskRepository.insertTask(
                TaskItem(
                    title = title.trim(),
                    durationMinutes = durationMinutes,
                    priority = priority,
                    scheduledTime = targetNineAm,
                    isCompleted = false
                )
            )
            scheduleDayUseCase(date = activeDate)
            syncMessageFlow.value = "Added task \"${title.trim()}\" (${durationMinutes}m)"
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
        viewModelScope.launch {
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
            selectedDateFlow.value = targetDate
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
            syncMessageFlow.value = "Voice scheduled \"${title.trim()}\" • $dateLabel • ${durationMinutes}m • $prioLabel"
        }
    }

    fun addTimeBlock(
        title: String,
        startHour: Int,
        startMinute: Int,
        durationMinutes: Int,
        colorHex: String,
        category: String = "Personal"
    ) {
        viewModelScope.launch {
            val date = selectedDateFlow.value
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
            syncMessageFlow.value = "Added time block \"${title.trim()}\""
        }
    }

    fun addHabit(
        title: String,
        frequency: String = "DAILY",
        colorHex: String = "#10B981",
        iconName: String = "check"
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            db.habitDao().insertHabit(
                Habit(
                    title = title.trim(),
                    frequency = frequency,
                    colorHex = colorHex,
                    iconName = iconName,
                    streakCount = 0,
                    bestStreak = 0
                )
            )
            syncMessageFlow.value = "Added habit \"${title.trim()}\""
        }
    }

    fun updateTimeBlock(updatedBlock: TimeBlock) {
        viewModelScope.launch {
            db.timeBlockDao().updateTimeBlock(updatedBlock)
            scheduleDayUseCase(date = selectedDateFlow.value)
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
            syncMessageFlow.value = "Created routine \"${title.trim()}\""
        }
    }
}
