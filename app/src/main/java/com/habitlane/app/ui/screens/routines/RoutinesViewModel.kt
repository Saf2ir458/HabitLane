package com.habitlane.app.ui.screens.routines

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.habitlane.app.data.local.HabitLaneDatabase
import com.habitlane.app.data.local.entity.CareProtocol
import com.habitlane.app.data.local.entity.FrequencyType
import com.habitlane.app.data.local.entity.Habit
import com.habitlane.app.data.local.entity.HabitLog
import com.habitlane.app.data.local.entity.ProtocolType
import com.habitlane.app.data.local.entity.Routine
import com.habitlane.app.data.local.entity.RoutineStep
import com.habitlane.app.data.repository.CareRepositoryImpl
import com.habitlane.app.ui.components.RoutineItemData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.max

enum class RoutinesTab {
    ROUTINES,
    HABITS_AND_MEDS
}

@Immutable
data class CareProtocolItem(
    val protocol: CareProtocol,
    val isCompletedToday: Boolean,
    val nextDueDateString: String
)

@Immutable
data class HabitDisplayItem(
    val habit: Habit,
    val isCompletedToday: Boolean,
    val formattedStreak: String = "🔥 ${habit.streakCount} days"
)

@Immutable
data class RoutinesUiState(
    val selectedTab: RoutinesTab = RoutinesTab.ROUTINES,
    val selectedCategory: String = "All",
    val routines: List<RoutineItemData> = emptyList(),
    val habits: List<HabitDisplayItem> = emptyList(),
    val pillsAndSupplements: List<CareProtocolItem> = emptyList(),
    val rotatingCareCycles: List<CareProtocolItem> = emptyList()
)

class RoutinesViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HabitLaneDatabase.getDatabase(application)
    private val careRepository = CareRepositoryImpl(db.careProtocolDao())

    private val selectedTabFlow = MutableStateFlow(RoutinesTab.ROUTINES)
    private val selectedCategoryFlow = MutableStateFlow("All")
    private val refreshTrigger = MutableStateFlow(0)

    private val routinesWithStepsFlow = combine(
        db.routineDao().getAllRoutinesFlow(),
        db.routineStepDao().getAllStepsFlow()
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

    private val habitsWithLogsFlow = combine(
        db.habitDao().getAllHabitsFlow(),
        db.habitLogDao().getAllLogsFlow()
    ) { habitsList, allLogs ->
        val today = LocalDate.now()
        val zoneId = ZoneId.systemDefault()
        val startOfDay = LocalDateTime.of(today, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
        val endOfDay = LocalDateTime.of(today, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()

        habitsList.map { habit ->
            val isCompleted = allLogs.any {
                it.habitId == habit.id && it.completedDate in startOfDay..endOfDay
            }
            HabitDisplayItem(
                habit = habit,
                isCompletedToday = isCompleted,
                formattedStreak = "🔥 ${habit.streakCount} days"
            )
        }
    }

    val uiState: StateFlow<RoutinesUiState>

    init {
        val protocolsFlow = careRepository.getAllProtocolsFlow()
        val tabAndCategoryFlow = combine(selectedTabFlow, selectedCategoryFlow) { tab, cat -> tab to cat }
        val routinesAndHabitsFlow = combine(routinesWithStepsFlow, habitsWithLogsFlow) { r, h -> r to h }

        uiState = combine(
            tabAndCategoryFlow,
            routinesAndHabitsFlow,
            protocolsFlow,
            refreshTrigger
        ) { (tab, category), (routinesList, habitsList), protocols, _ ->
            val today = LocalDate.now()
            val zoneId = ZoneId.systemDefault()
            val startOfDay = LocalDateTime.of(today, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
            val endOfDay = LocalDateTime.of(today, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()

            val filteredRoutines = if (category == "All") {
                routinesList
            } else {
                routinesList.filter { it.category.equals(category, ignoreCase = true) }
            }

            val pills = mutableListOf<CareProtocolItem>()
            val cycles = mutableListOf<CareProtocolItem>()

            protocols.forEach { protocol ->
                val isCompleted = careRepository.isCompletedOnDate(protocol.id, startOfDay, endOfDay)
                val dueDateStr = computeDueDateString(protocol, today)
                val item = CareProtocolItem(protocol, isCompleted, dueDateStr)

                if (protocol.protocolType == ProtocolType.MEDICATION || protocol.frequencyType == FrequencyType.DAILY) {
                    pills.add(item)
                } else {
                    cycles.add(item)
                }
            }

            RoutinesUiState(
                selectedTab = tab,
                selectedCategory = category,
                routines = filteredRoutines,
                habits = habitsList,
                pillsAndSupplements = pills,
                rotatingCareCycles = cycles
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = RoutinesUiState()
        )
    }

    private suspend fun computeDueDateString(protocol: CareProtocol, today: LocalDate): String {
        if (protocol.frequencyType == FrequencyType.DAILY) return "Today"
        val intervalDays = protocol.intervalDays ?: 3
        val logs = db.careProtocolDao().getCareLogsForProtocolFlow(protocol.id).first()
        if (logs.isEmpty()) return "Due Today"
        val lastCompletionTime = logs.first().completedAtTimestamp
        val lastDate = Instant.ofEpochMilli(lastCompletionTime).atZone(ZoneId.systemDefault()).toLocalDate()
        val nextDue = lastDate.plusDays(intervalDays.toLong())

        return when {
            nextDue.isEqual(today) -> "Due Today"
            nextDue.isEqual(today.plusDays(1)) -> "Tomorrow"
            nextDue.isBefore(today) -> "Overdue"
            else -> nextDue.format(DateTimeFormatter.ofPattern("MMM d"))
        }
    }

    fun selectTab(tab: RoutinesTab) {
        selectedTabFlow.value = tab
    }

    fun selectCategory(category: String) {
        selectedCategoryFlow.value = category
    }

    fun addRoutine(
        title: String,
        category: String,
        colorHex: String,
        iconName: String,
        targetDays: String,
        steps: List<Pair<String, Int>> = emptyList()
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val newRoutineId = db.routineDao().insertRoutine(
                Routine(
                    title = title.trim(),
                    category = category,
                    colorHex = colorHex,
                    iconName = iconName,
                    targetDays = targetDays
                )
            )

            val finalSteps = if (steps.isNotEmpty()) {
                steps
            } else {
                listOf("Start $title" to 5)
            }

            finalSteps.forEachIndexed { idx, (stepTitle, durationMins) ->
                db.routineStepDao().insertStep(
                    RoutineStep(
                        routineId = newRoutineId,
                        title = stepTitle,
                        durationMinutes = durationMins,
                        isCompleted = false,
                        orderIndex = idx
                    )
                )
            }
        }
    }

    fun deleteRoutine(routineId: Long) {
        viewModelScope.launch {
            db.routineStepDao().deleteStepsForRoutine(routineId)
            db.routineDao().deleteRoutineById(routineId)
        }
    }

    fun addHabit(title: String, frequency: String, colorHex: String, iconName: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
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
        }
    }

    fun updateHabit(updatedHabit: Habit) {
        viewModelScope.launch {
            db.habitDao().updateHabit(updatedHabit)
        }
    }

    fun deleteHabit(habitId: Long) {
        viewModelScope.launch {
            db.habitLogDao().deleteLogsForHabit(habitId)
            db.habitDao().deleteHabitById(habitId)
        }
    }

    fun restoreHabit(habit: Habit) {
        viewModelScope.launch {
            db.habitDao().insertHabit(habit)
        }
    }

    private val userPrefs = com.habitlane.app.data.local.UserPreferencesManager.getInstance(application)

    fun toggleHabit(habitId: Long) {
        viewModelScope.launch {
            val today = LocalDate.now()
            val zoneId = ZoneId.systemDefault()
            val startOfDay = LocalDateTime.of(today, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
            val endOfDay = LocalDateTime.of(today, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()

            val existingLog = db.habitLogDao().getLogForHabitOnDate(habitId, startOfDay, endOfDay)
            val habit = db.habitDao().getHabitById(habitId) ?: return@launch

            if (existingLog != null) {
                db.habitLogDao().deleteLogForDate(habitId, startOfDay, endOfDay)
                val newStreak = max(0, habit.streakCount - 1)
                db.habitDao().updateHabit(habit.copy(streakCount = newStreak))
            } else {
                db.habitLogDao().insertLog(
                    HabitLog(
                        habitId = habitId,
                        completedDate = startOfDay
                    )
                )
                val newStreak = habit.streakCount + 1
                val newBest = max(habit.bestStreak, newStreak)
                db.habitDao().updateHabit(habit.copy(streakCount = newStreak, bestStreak = newBest))
                userPrefs.awardXp(20)
            }
        }
    }

    fun toggleCare(protocolId: Long) {
        viewModelScope.launch {
            careRepository.toggleCareCompletion(protocolId)
            userPrefs.awardXp(15)
            refreshTrigger.value += 1
        }
    }
}
