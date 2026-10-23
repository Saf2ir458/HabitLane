package com.habitlane.app.ui.screens.insights

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.habitlane.app.data.local.HabitLaneDatabase
import com.habitlane.app.data.local.MomentumState
import com.habitlane.app.data.local.UserPreferencesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

enum class AnalyticsRange(val label: String, val days: Int) {
    WEEKLY("7 DAYS", 7),
    MONTHLY("30 DAYS", 30)
}

@Immutable
data class DailyBarPoint(
    val date: LocalDate,
    val label: String,
    val xpEarned: Int,
    val itemsCompleted: Int,
    val isShieldProtected: Boolean
)

@Immutable
data class HeatmapCell(
    val date: LocalDate,
    val intensityLevel: Int, // 0..4
    val xpEarned: Int,
    val isShieldProtected: Boolean,
    val isToday: Boolean
)

@Immutable
data class DailyQuestItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val xpRewardText: String,
    val progress: Int,
    val target: Int,
    val isCompleted: Boolean
)

@Immutable
data class MilestoneBadge(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val currentValue: Int,
    val targetValue: Int,
    val isUnlocked: Boolean
) {
    val progressFraction: Float
        get() = if (targetValue > 0) (currentValue.toFloat() / targetValue.toFloat()).coerceIn(0f, 1f) else 0f
}

@Immutable
data class InsightsUiState(
    val momentum: MomentumState = MomentumState(),
    val selectedRange: AnalyticsRange = AnalyticsRange.WEEKLY,
    val barPoints: List<DailyBarPoint> = emptyList(),
    val heatmapCells: List<HeatmapCell> = emptyList(),
    val dailyQuests: List<DailyQuestItem> = emptyList(),
    val badges: List<MilestoneBadge> = emptyList(),
    val totalCompletedTasks: Int = 0,
    val totalHabitCheckins: Int = 0,
    val totalFocusMinutes: Int = 0,
    val activeDaysInRange: Int = 0,
    val rangeConsistencyPercent: Int = 0
)

class InsightsViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HabitLaneDatabase.getDatabase(application)
    private val userPrefs = UserPreferencesManager.getInstance(application)
    private val selectedRangeFlow = MutableStateFlow(AnalyticsRange.WEEKLY)

    val uiState: StateFlow<InsightsUiState>

    init {
        userPrefs.evaluateDailyStreakAndShields()

        val allTasksFlow = db.taskDao().getAllTasksFlow()
        val allHabitLogsFlow = db.habitLogDao().getAllLogsFlow()
        val allFocusSessionsFlow = db.focusSessionDao().getAllSessionsFlow()

        uiState = combine(
            userPrefs.momentumState,
            selectedRangeFlow,
            allTasksFlow,
            allHabitLogsFlow,
            allFocusSessionsFlow
        ) { momentum, range, allTasks, allHabitLogs, allFocusSessions ->
            val today = LocalDate.now()
            val zoneId = ZoneId.systemDefault()
            val dayFormatter = DateTimeFormatter.ofPattern("EEE")
            val shortDateFormatter = DateTimeFormatter.ofPattern("M/d")

            // Group completions by date
            val tasksByDate = allTasks
                .filter { it.isCompleted }
                .groupBy { task ->
                    val ts = task.scheduledTime ?: System.currentTimeMillis()
                    Instant.ofEpochMilli(ts).atZone(zoneId).toLocalDate()
                }

            val habitsByDate = allHabitLogs.groupBy { log ->
                Instant.ofEpochMilli(log.completedDate).atZone(zoneId).toLocalDate()
            }

            val focusByDate = allFocusSessions.groupBy { session ->
                Instant.ofEpochMilli(session.timestamp).atZone(zoneId).toLocalDate()
            }

            // Build Bar Chart Points for selected range (7 or 30 days)
            val barList = (range.days - 1 downTo 0).map { offset ->
                val date = today.minusDays(offset.toLong())
                val dateStr = date.toString()
                val tasksDone = tasksByDate[date]?.size ?: 0
                val habitsDone = habitsByDate[date]?.size ?: 0
                val focusDone = focusByDate[date]?.size ?: 0
                val itemsCount = tasksDone + habitsDone + focusDone
                val recordedXp = momentum.dailyXpHistory[dateStr] ?: (tasksDone * 15 + habitsDone * 20 + focusDone * 30)
                val shieldUsed = dateStr in momentum.shieldUsedDates

                DailyBarPoint(
                    date = date,
                    label = if (range == AnalyticsRange.WEEKLY) {
                        if (offset == 0) "Today" else date.format(dayFormatter)
                    } else {
                        date.format(shortDateFormatter)
                    },
                    xpEarned = recordedXp,
                    itemsCompleted = itemsCount,
                    isShieldProtected = shieldUsed
                )
            }

            val activeDays = barList.count { it.xpEarned > 0 || it.itemsCompleted > 0 || it.isShieldProtected }
            val consistencyPct = ((activeDays.toFloat() / range.days.toFloat()) * 100).toInt().coerceIn(0, 100)

            // Build 12-Week (84-Day) Consistency Heatmap
            val heatmapList = (83 downTo 0).map { offset ->
                val date = today.minusDays(offset.toLong())
                val dateStr = date.toString()
                val tasksDone = tasksByDate[date]?.size ?: 0
                val habitsDone = habitsByDate[date]?.size ?: 0
                val focusDone = focusByDate[date]?.size ?: 0
                val xp = momentum.dailyXpHistory[dateStr] ?: (tasksDone * 15 + habitsDone * 20 + focusDone * 30)
                val shieldUsed = dateStr in momentum.shieldUsedDates

                val level = when {
                    xp >= 90 -> 4
                    xp >= 55 -> 3
                    xp >= 25 -> 2
                    xp > 0 -> 1
                    else -> 0
                }

                HeatmapCell(
                    date = date,
                    intensityLevel = level,
                    xpEarned = xp,
                    isShieldProtected = shieldUsed,
                    isToday = offset == 0
                )
            }

            // Today's Quests
            val todayTasksDone = tasksByDate[today]?.size ?: 0
            val todayHabitsDone = habitsByDate[today]?.size ?: 0
            val todayFocusDone = focusByDate[today]?.size ?: 0
            val todayActions = todayTasksDone + todayHabitsDone

            val quests = listOf(
                DailyQuestItem(
                    id = "quest_morning_top3",
                    title = "Lock In Morning Top-3",
                    subtitle = "Choose your 3 priority wins on Home",
                    xpRewardText = "+25 XP",
                    progress = if (momentum.isMorningPlanDoneToday) 1 else 0,
                    target = 1,
                    isCompleted = momentum.isMorningPlanDoneToday
                ),
                DailyQuestItem(
                    id = "quest_three_wins",
                    title = "Complete 3 Daily Wins",
                    subtitle = "Check off 3 tasks or habits today",
                    xpRewardText = "+45 XP",
                    progress = todayActions.coerceAtMost(3),
                    target = 3,
                    isCompleted = todayActions >= 3
                ),
                DailyQuestItem(
                    id = "quest_deep_session",
                    title = "Deep Focus or Evening Wrap",
                    subtitle = "Finish a Focus Sprint, Live Routine, or Evening Review",
                    xpRewardText = "+40 XP",
                    progress = if (todayFocusDone > 0 || momentum.isEveningReviewDoneToday || momentum.liveRoutinesCompletedCount > 0) 1 else 0,
                    target = 1,
                    isCompleted = todayFocusDone > 0 || momentum.isEveningReviewDoneToday
                )
            )

            val totalCompletedTasksCount = allTasks.count { it.isCompleted }
            val totalHabitLogsCount = allHabitLogs.size
            val totalFocusMinsCount = allFocusSessions.sumOf { it.durationMinutes }
            val totalAllWins = totalCompletedTasksCount + totalHabitLogsCount

            // 8 Milestone Badges
            val badgeList = listOf(
                MilestoneBadge(
                    id = "badge_first_flow",
                    title = "First Flow",
                    description = "Complete your first task or habit in HabitLane",
                    iconKey = "bolt",
                    currentValue = totalAllWins.coerceAtMost(1),
                    targetValue = 1,
                    isUnlocked = totalAllWins >= 1 || momentum.totalXp > 0
                ),
                MilestoneBadge(
                    id = "badge_top3_sniper",
                    title = "Top-3 Sniper",
                    description = "Lock in & crush all 3 Morning Focus tasks",
                    iconKey = "star",
                    currentValue = if (momentum.isTopThreeBonusClaimedToday) 1 else if (momentum.isMorningPlanDoneToday) 1 else 0,
                    targetValue = 1,
                    isUnlocked = momentum.isTopThreeBonusClaimedToday || momentum.isMorningPlanDoneToday
                ),
                MilestoneBadge(
                    id = "badge_routine_architect",
                    title = "Routine Architect",
                    description = "Finish a guided Live Routine player session",
                    iconKey = "play",
                    currentValue = momentum.liveRoutinesCompletedCount.coerceAtMost(1),
                    targetValue = 1,
                    isUnlocked = momentum.liveRoutinesCompletedCount >= 1
                ),
                MilestoneBadge(
                    id = "badge_deep_focus",
                    title = "Deep Focus",
                    description = "Log 60+ minutes of distraction-free Focus Sprints",
                    iconKey = "timer",
                    currentValue = totalFocusMinsCount.coerceAtMost(60),
                    targetValue = 60,
                    isUnlocked = totalFocusMinsCount >= 60
                ),
                MilestoneBadge(
                    id = "badge_shield_bearer",
                    title = "Shield Bearer",
                    description = "Fill your vault with 3/3 Streak Shields",
                    iconKey = "shield",
                    currentValue = momentum.streakShields,
                    targetValue = 3,
                    isUnlocked = momentum.streakShields >= 3
                ),
                MilestoneBadge(
                    id = "badge_phoenix",
                    title = "Phoenix Comeback",
                    description = "Protect your streak across a 1–3 day break",
                    iconKey = "fire",
                    currentValue = momentum.phoenixComebacksCount.coerceAtMost(1),
                    targetValue = 1,
                    isUnlocked = momentum.phoenixComebacksCount >= 1
                ),
                MilestoneBadge(
                    id = "badge_vanguard_7",
                    title = "7-Day Vanguard",
                    description = "Reach a 7-day consistency streak (1.5x XP)",
                    iconKey = "trophy",
                    currentValue = momentum.bestStreakDays.coerceAtMost(7),
                    targetValue = 7,
                    isUnlocked = momentum.bestStreakDays >= 7
                ),
                MilestoneBadge(
                    id = "badge_centurion",
                    title = "Centurion 1K",
                    description = "Earn 1,000+ total XP across your journey",
                    iconKey = "crown",
                    currentValue = momentum.totalXp.coerceAtMost(1000),
                    targetValue = 1000,
                    isUnlocked = momentum.totalXp >= 1000
                )
            )

            InsightsUiState(
                momentum = momentum,
                selectedRange = range,
                barPoints = barList,
                heatmapCells = heatmapList,
                dailyQuests = quests,
                badges = badgeList,
                totalCompletedTasks = totalCompletedTasksCount,
                totalHabitCheckins = totalHabitLogsCount,
                totalFocusMinutes = totalFocusMinsCount,
                activeDaysInRange = activeDays,
                rangeConsistencyPercent = consistencyPct
            )
        }.flowOn(Dispatchers.Default).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = InsightsUiState(momentum = userPrefs.momentumState.value)
        )
    }

    fun selectRange(range: AnalyticsRange) {
        selectedRangeFlow.value = range
    }
}
