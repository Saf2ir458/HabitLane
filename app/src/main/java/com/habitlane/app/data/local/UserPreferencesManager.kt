package com.habitlane.app.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class AppThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

@Immutable
data class PlayerLevelInfo(
    val level: Int,
    val rankTitle: String,
    val currentXp: Int,
    val xpIntoCurrentLevel: Int,
    val xpNeededForNextLevel: Int,
    val levelProgress: Float,
    val multiplier: Float
)

@Immutable
data class XpGainRewardEvent(
    val id: Long = System.currentTimeMillis(),
    val xpEarned: Int,
    val baseXp: Int,
    val multiplier: Float,
    val flaskTier: Int, // 1 = x1.5 (2 tasks/timers), 2 = x2.0 (3 tasks/timers), 3 = x3.0 (4+ tasks/timers)
    val comboCountToday: Int = 1,
    val sourceTitle: String,
    val previousLevel: Int,
    val newLevelInfo: PlayerLevelInfo,
    val boostExpiresAtMillis: Long
) {
    val didLevelUp: Boolean
        get() = newLevelInfo.level > previousLevel

    val multiplierLabel: String
        get() = when {
            multiplier >= 3.0f -> "x3.0"
            multiplier >= 2.0f -> "x2.0"
            multiplier >= 1.5f -> "x1.5"
            else -> "x1.0"
        }
}

@Immutable
data class MomentumState(
    val totalXp: Int = 0,
    val levelInfo: PlayerLevelInfo = calculateLevelInfo(0, 1),
    val streakDays: Int = 1,
    val bestStreakDays: Int = 1,
    val streakShields: Int = 2,
    val maxShields: Int = 3,
    val xpTowardNextShield: Int = 0,
    val shieldProtectedGapDays: Int = 0,
    val phoenixComebacksCount: Int = 0,
    val topThreeTaskIds: Set<Long> = emptySet(),
    val isMorningPlanDoneToday: Boolean = false,
    val isTopThreeBonusClaimedToday: Boolean = false,
    val isEveningReviewDoneToday: Boolean = false,
    val todayMood: String? = null,
    val liveRoutinesCompletedCount: Int = 0,
    val dailyXpHistory: Map<String, Int> = emptyMap(),
    val shieldUsedDates: Set<String> = emptySet(),
    val activeFlaskTier: Int = 0, // 0 = 1.0x, 1 = x1.5, 2 = x2.0, 3 = x3.0
    val comboCountToday: Int = 0,
    val comboExpiresAtMillis: Long = 0L,
    val focusArchetype: String = "Deep Work Architect",
    val dailyTaskGoal: Int = 4,
    val wakeUpTime: String = "07:30 AM"
) {
    val isBoostActive: Boolean
        get() = activeFlaskTier > 0 && comboExpiresAtMillis > System.currentTimeMillis()

    val activeMultiplier: Float
        get() = when {
            activeFlaskTier >= 3 -> 3.0f
            activeFlaskTier == 2 -> 2.0f
            activeFlaskTier == 1 -> 1.5f
            else -> levelInfo.multiplier
        }

    val activeMultiplierBadgeText: String
        get() = when (activeFlaskTier) {
            3 -> "x3.0 XP"
            2 -> "x2.0 XP"
            1 -> "x1.5 XP"
            else -> "x1.0 XP"
        }
}

fun calculateLevelInfo(totalXp: Int, streakDays: Int): PlayerLevelInfo {
    val thresholds = listOf(0, 100, 250, 500, 850, 1300, 1900, 2600, 3500, 4600, 6000)
    var level = 1
    for (i in 1 until thresholds.size) {
        if (totalXp >= thresholds[i]) {
            level = i + 1
        } else {
            break
        }
    }
    val currentFloor = thresholds.getOrElse(level - 1) { thresholds.last() + (level - thresholds.size) * 1500 }
    val nextCeiling = thresholds.getOrElse(level) { currentFloor + 1500 }
    val span = (nextCeiling - currentFloor).coerceAtLeast(1)
    val into = (totalXp - currentFloor).coerceAtLeast(0)
    val progress = (into.toFloat() / span.toFloat()).coerceIn(0f, 1f)

    val rankTitle = when (level) {
        1 -> "Initiate"
        2 -> "Builder"
        3 -> "Architect"
        4 -> "Vanguard"
        5 -> "Luminary"
        else -> "Apex"
    }

    val multiplier = when {
        streakDays >= 7 -> 1.5f
        streakDays >= 3 -> 1.2f
        else -> 1.0f
    }

    return PlayerLevelInfo(
        level = level,
        rankTitle = rankTitle,
        currentXp = totalXp,
        xpIntoCurrentLevel = into,
        xpNeededForNextLevel = span,
        levelProgress = progress,
        multiplier = multiplier
    )
}

class UserPreferencesManager private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _userName = MutableStateFlow(
        (prefs.getString(KEY_USER_NAME, "") ?: "").let { raw ->
            if (raw.equals("Andhika", ignoreCase = true) || raw.equals("Friend", ignoreCase = true)) "" else raw
        }
    )
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userEmail = MutableStateFlow(
        (prefs.getString(KEY_USER_EMAIL, "") ?: "").let { raw ->
            if (raw.contains("andhikagonzales", ignoreCase = true)) "" else raw
        }
    )
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _hasCompletedOnboarding = MutableStateFlow(
        prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
    )
    val hasCompletedOnboarding: StateFlow<Boolean> = _hasCompletedOnboarding.asStateFlow()

    private val _hasCompletedPersonalizationSetup = MutableStateFlow(
        prefs.getBoolean(KEY_PERSONALIZATION_SETUP_COMPLETED, false)
    )
    val hasCompletedPersonalizationSetup: StateFlow<Boolean> = _hasCompletedPersonalizationSetup.asStateFlow()

    private val _themeMode = MutableStateFlow(AppThemeMode.LIGHT)
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _soundAndHapticsEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_SOUND_HAPTICS_ENABLED, true)
    )
    val soundAndHapticsEnabled: StateFlow<Boolean> = _soundAndHapticsEnabled.asStateFlow()

    private val _focusDurationMinutes = MutableStateFlow(
        prefs.getInt(KEY_FOCUS_DURATION_MINS, 25).coerceIn(1, 240)
    )
    val focusDurationMinutes: StateFlow<Int> = _focusDurationMinutes.asStateFlow()

    private val _shortBreakDurationMinutes = MutableStateFlow(
        prefs.getInt(KEY_SHORT_BREAK_MINS, 5).coerceIn(1, 60)
    )
    val shortBreakDurationMinutes: StateFlow<Int> = _shortBreakDurationMinutes.asStateFlow()

    private val _longBreakDurationMinutes = MutableStateFlow(
        prefs.getInt(KEY_LONG_BREAK_MINS, 15).coerceIn(1, 90)
    )
    val longBreakDurationMinutes: StateFlow<Int> = _longBreakDurationMinutes.asStateFlow()

    private val _momentumState = MutableStateFlow(loadMomentumState())
    val momentumState: StateFlow<MomentumState> = _momentumState.asStateFlow()

    private val _latestXpGainEvent = MutableStateFlow<XpGainRewardEvent?>(null)
    val latestXpGainEvent: StateFlow<XpGainRewardEvent?> = _latestXpGainEvent.asStateFlow()

    init {
        evaluateDailyStreakAndShields()
    }

    private fun loadMomentumState(): MomentumState {
        val todayStr = LocalDate.now().toString()
        val totalXp = prefs.getInt(KEY_TOTAL_XP, 0)
        val streakDays = prefs.getInt(KEY_STREAK_DAYS, 1).coerceAtLeast(1)
        val bestStreak = prefs.getInt(KEY_BEST_STREAK_DAYS, streakDays).coerceAtLeast(streakDays)
        val shields = prefs.getInt(KEY_STREAK_SHIELDS, 2).coerceIn(0, 3)
        val xpShieldProgress = prefs.getInt(KEY_XP_SHIELD_PROGRESS, 0)
        val shieldGapDays = prefs.getInt(KEY_LAST_SHIELD_GAP_DAYS, 0)
        val phoenixCount = prefs.getInt(KEY_PHOENIX_COUNT, 0)
        val liveRoutinesCount = prefs.getInt(KEY_LIVE_ROUTINES_COMPLETED, 0)

        val now = System.currentTimeMillis()
        val savedExpires = prefs.getLong(KEY_COMBO_EXPIRES_AT, 0L)
        val comboDate = prefs.getString(KEY_COMBO_COUNT_DATE, "") ?: ""
        val comboCountToday = if (comboDate == todayStr) {
            prefs.getInt(KEY_COMBO_COUNT_TODAY, 0).coerceAtLeast(0)
        } else {
            0
        }
        val savedTier = when {
            comboCountToday >= 4 -> 3
            comboCountToday == 3 -> 2
            comboCountToday == 2 -> 1
            savedExpires > now -> prefs.getInt(KEY_COMBO_FLASK_TIER, 0).coerceIn(0, 3)
            else -> 0
        }

        val archetype = prefs.getString(KEY_FOCUS_ARCHETYPE, "Daily Momentum") ?: "Daily Momentum"
        val dailyGoal = prefs.getInt(KEY_DAILY_TASK_GOAL, 4).coerceIn(1, 20)
        val wakeUp = prefs.getString(KEY_WAKE_UP_TIME, "07:30 AM") ?: "07:30 AM"

        val top3Date = prefs.getString(KEY_TOP_THREE_DATE, "") ?: ""
        val top3Ids = if (top3Date == todayStr) {
            (prefs.getString(KEY_TOP_THREE_IDS, "") ?: "")
                .split(",")
                .mapNotNull { it.trim().toLongOrNull() }
                .toSet()
        } else {
            emptySet()
        }

        val morningDone = prefs.getString(KEY_MORNING_PLAN_DONE_DATE, "") == todayStr
        val top3BonusClaimed = prefs.getString(KEY_TOP_THREE_BONUS_DATE, "") == todayStr
        val eveningDone = prefs.getString(KEY_EVENING_REVIEW_DONE_DATE, "") == todayStr
        val todayMood = if (prefs.getString(KEY_MOOD_DATE, "") == todayStr) {
            prefs.getString(KEY_TODAY_MOOD, null)
        } else null

        val historyRaw = prefs.getString(KEY_DAILY_XP_HISTORY, "") ?: ""
        val historyMap = mutableMapOf<String, Int>()
        if (historyRaw.isNotBlank()) {
            historyRaw.split(";").forEach { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) {
                    val dateKey = parts[0].trim()
                    val xpVal = parts[1].trim().toIntOrNull() ?: 0
                    if (dateKey.isNotEmpty() && xpVal > 0) {
                        historyMap[dateKey] = xpVal
                    }
                }
            }
        }

        val shieldDatesRaw = prefs.getString(KEY_SHIELD_USED_DATES, "") ?: ""
        val shieldDates = shieldDatesRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

        return MomentumState(
            totalXp = totalXp,
            levelInfo = calculateLevelInfo(totalXp, streakDays),
            streakDays = streakDays,
            bestStreakDays = bestStreak,
            streakShields = shields,
            maxShields = 3,
            xpTowardNextShield = xpShieldProgress,
            shieldProtectedGapDays = shieldGapDays,
            phoenixComebacksCount = phoenixCount,
            topThreeTaskIds = top3Ids,
            isMorningPlanDoneToday = morningDone,
            isTopThreeBonusClaimedToday = top3BonusClaimed,
            isEveningReviewDoneToday = eveningDone,
            todayMood = todayMood,
            liveRoutinesCompletedCount = liveRoutinesCount,
            dailyXpHistory = historyMap,
            shieldUsedDates = shieldDates,
            activeFlaskTier = savedTier,
            comboCountToday = comboCountToday,
            comboExpiresAtMillis = if (savedTier > 0) maxOf(savedExpires, now + 10L * 60_000L) else 0L,
            focusArchetype = archetype,
            dailyTaskGoal = dailyGoal,
            wakeUpTime = wakeUp
        )
    }

    /**
     * Evaluates if the user missed 1–3 days and automatically deploys a Streak Shield
     * so they don't lose their streak after a busy 2–3 day stretch.
     */
    fun evaluateDailyStreakAndShields() {
        val today = LocalDate.now()
        val todayStr = today.toString()
        val lastActiveStr = prefs.getString(KEY_LAST_ACTIVE_DATE, null)

        if (lastActiveStr == null) {
            prefs.edit()
                .putString(KEY_LAST_ACTIVE_DATE, todayStr)
                .putInt(KEY_STREAK_DAYS, 1)
                .putInt(KEY_BEST_STREAK_DAYS, 1)
                .putInt(KEY_STREAK_SHIELDS, 2)
                .apply()
            _momentumState.value = loadMomentumState()
            return
        }

        if (lastActiveStr == todayStr) return

        val lastDate = runCatching { LocalDate.parse(lastActiveStr) }.getOrNull() ?: today
        val daysBetween = ChronoUnit.DAYS.between(lastDate, today).toInt()

        var currentStreak = prefs.getInt(KEY_STREAK_DAYS, 1).coerceAtLeast(1)
        var bestStreak = prefs.getInt(KEY_BEST_STREAK_DAYS, currentStreak)
        var shields = prefs.getInt(KEY_STREAK_SHIELDS, 2).coerceIn(0, 3)
        var phoenixCount = prefs.getInt(KEY_PHOENIX_COUNT, 0)
        var gapDaysProtected = 0

        val shieldDatesSet = (prefs.getString(KEY_SHIELD_USED_DATES, "") ?: "")
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toMutableSet()

        if (daysBetween == 1) {
            currentStreak += 1
        } else if (daysBetween in 2..4) {
            val missedDays = daysBetween - 1
            if (shields > 0) {
                shields = (shields - 1).coerceAtLeast(0)
                currentStreak += 1
                phoenixCount += 1
                gapDaysProtected = missedDays
                for (d in 1..missedDays) {
                    shieldDatesSet.add(lastDate.plusDays(d.toLong()).toString())
                }
            } else {
                currentStreak = 1
            }
        } else if (daysBetween > 4) {
            currentStreak = 1
        }

        if (currentStreak > bestStreak) {
            bestStreak = currentStreak
        }

        prefs.edit()
            .putString(KEY_LAST_ACTIVE_DATE, todayStr)
            .putInt(KEY_STREAK_DAYS, currentStreak)
            .putInt(KEY_BEST_STREAK_DAYS, bestStreak)
            .putInt(KEY_STREAK_SHIELDS, shields)
            .putInt(KEY_PHOENIX_COUNT, phoenixCount)
            .putInt(KEY_LAST_SHIELD_GAP_DAYS, gapDaysProtected)
            .putString(KEY_SHIELD_USED_DATES, shieldDatesSet.joinToString(","))
            .apply()

        _momentumState.value = loadMomentumState()
    }

    /**
     * Awards +XP with our Multi-Task & Multi-Timer Combo Multiplier:
     * - 1st task/timer completed: 1.0x Base XP (builds momentum)
     * - 2nd task/timer completed: x1.5 XP Multiplier
     * - 3rd task/timer completed: x2.0 XP Multiplier
     * - 4th+ task/timer completed: x3.0 XP Supernova Multiplier
     */
    fun awardXp(
        basePoints: Int,
        sourceTitle: String = "Task Completed",
        triggerCelebration: Boolean = true
    ): Int {
        if (basePoints <= 0) return 0
        evaluateDailyStreakAndShields()

        val now = System.currentTimeMillis()
        val todayStr = LocalDate.now().toString()
        val current = _momentumState.value
        val prevLevel = current.levelInfo.level

        val prevComboDate = prefs.getString(KEY_COMBO_COUNT_DATE, "") ?: ""
        val prevComboCount = if (prevComboDate == todayStr) {
            prefs.getInt(KEY_COMBO_COUNT_TODAY, 0).coerceAtLeast(0)
        } else {
            0
        }
        val newComboCount = prevComboCount + 1

        // Combo Multiplier scales as you complete 2, 3, or 4+ tasks/timers!
        val newFlaskTier = when {
            newComboCount >= 4 -> 3
            newComboCount == 3 -> 2
            newComboCount == 2 -> 1
            else -> 1 // Show x1.5 active boost unlocked for the next task!
        }
        val comboMultiplier = when {
            newComboCount >= 4 -> 3.0f
            newComboCount == 3 -> 2.0f
            newComboCount == 2 -> 1.5f
            else -> 1.0f
        }
        val effectiveMultiplier = maxOf(comboMultiplier, current.levelInfo.multiplier)
        val newExpiresAt = now + (30L * 60L * 1000L) // 30-minute active combo window

        val multipliedPoints = kotlin.math.round(basePoints * effectiveMultiplier).toInt().coerceAtLeast(basePoints)
        val newTotalXp = current.totalXp + multipliedPoints

        var shieldProgress = current.xpTowardNextShield + multipliedPoints
        var shields = current.streakShields
        while (shieldProgress >= 150) {
            shieldProgress -= 150
            if (shields < 3) {
                shields += 1
            }
        }

        val updatedHistory = current.dailyXpHistory.toMutableMap()
        updatedHistory[todayStr] = (updatedHistory[todayStr] ?: 0) + multipliedPoints

        val serializedHistory = updatedHistory.entries
            .sortedByDescending { it.key }
            .take(100)
            .joinToString(";") { "${it.key}:${it.value}" }

        prefs.edit()
            .putInt(KEY_TOTAL_XP, newTotalXp)
            .putInt(KEY_STREAK_SHIELDS, shields)
            .putInt(KEY_XP_SHIELD_PROGRESS, shieldProgress)
            .putString(KEY_DAILY_XP_HISTORY, serializedHistory)
            .putString(KEY_LAST_ACTIVE_DATE, todayStr)
            .putString(KEY_COMBO_COUNT_DATE, todayStr)
            .putInt(KEY_COMBO_COUNT_TODAY, newComboCount)
            .putInt(KEY_COMBO_FLASK_TIER, newFlaskTier)
            .putLong(KEY_COMBO_EXPIRES_AT, newExpiresAt)
            .apply()

        val updatedState = loadMomentumState()
        _momentumState.value = updatedState

        if (triggerCelebration) {
            _latestXpGainEvent.value = XpGainRewardEvent(
                xpEarned = multipliedPoints,
                baseXp = basePoints,
                multiplier = effectiveMultiplier,
                flaskTier = newFlaskTier,
                comboCountToday = newComboCount,
                sourceTitle = sourceTitle,
                previousLevel = prevLevel,
                newLevelInfo = updatedState.levelInfo,
                boostExpiresAtMillis = newExpiresAt
            )
        }

        return multipliedPoints
    }

    fun dismissLatestXpGainEvent() {
        _latestXpGainEvent.value = null
    }

    fun saveSetupWizardPreferences(
        name: String,
        focusArchetype: String,
        focusDurationMins: Int,
        dailyTaskGoal: Int,
        wakeUpTime: String
    ) {
        val trimmedName = name.trim().ifBlank { _userName.value.ifBlank { "Alex" } }
        val safeFocusMins = focusDurationMins.coerceIn(10, 180)
        val safeGoal = dailyTaskGoal.coerceIn(1, 20)
        _userName.value = trimmedName
        _focusDurationMinutes.value = safeFocusMins
        _hasCompletedOnboarding.value = true
        _hasCompletedPersonalizationSetup.value = true

        prefs.edit()
            .putString(KEY_USER_NAME, trimmedName)
            .putString(KEY_FOCUS_ARCHETYPE, focusArchetype)
            .putInt(KEY_FOCUS_DURATION_MINS, safeFocusMins)
            .putInt(KEY_DAILY_TASK_GOAL, safeGoal)
            .putString(KEY_WAKE_UP_TIME, wakeUpTime)
            .putBoolean(KEY_ONBOARDING_COMPLETED, true)
            .putBoolean(KEY_PERSONALIZATION_SETUP_COMPLETED, true)
            .apply()

        _momentumState.value = loadMomentumState()
    }

    fun lockInMorningTopThree(taskIds: Set<Long>): Int {
        val todayStr = LocalDate.now().toString()
        val wasAlreadyDone = prefs.getString(KEY_MORNING_PLAN_DONE_DATE, "") == todayStr
        prefs.edit()
            .putString(KEY_TOP_THREE_DATE, todayStr)
            .putString(KEY_TOP_THREE_IDS, taskIds.take(3).joinToString(","))
            .putString(KEY_MORNING_PLAN_DONE_DATE, todayStr)
            .apply()

        val earnedXp = if (!wasAlreadyDone) awardXp(25, "Top-3 Priorities Locked In", triggerCelebration = false) else 0
        _momentumState.value = loadMomentumState()
        return earnedXp
    }

    fun checkAndAwardTopThreeCompletionBonus(completedTaskIds: Set<Long>): Int {
        val current = _momentumState.value
        val todayStr = LocalDate.now().toString()
        if (current.topThreeTaskIds.isEmpty() || current.isTopThreeBonusClaimedToday) return 0

        if (completedTaskIds.containsAll(current.topThreeTaskIds)) {
            prefs.edit().putString(KEY_TOP_THREE_BONUS_DATE, todayStr).apply()
            val bonus = awardXp(50, "All Top-3 Tasks Crushed!", triggerCelebration = true)
            _momentumState.value = loadMomentumState()
            return bonus
        }
        return 0
    }

    fun completeEveningReview(mood: String): Int {
        val todayStr = LocalDate.now().toString()
        val wasAlreadyDone = prefs.getString(KEY_EVENING_REVIEW_DONE_DATE, "") == todayStr
        prefs.edit()
            .putString(KEY_EVENING_REVIEW_DONE_DATE, todayStr)
            .putString(KEY_MOOD_DATE, todayStr)
            .putString(KEY_TODAY_MOOD, mood)
            .apply()

        val earnedXp = if (!wasAlreadyDone) awardXp(40, "Evening Wind-Down Complete") else 0
        _momentumState.value = loadMomentumState()
        return earnedXp
    }

    fun recordLiveRoutineCompletion(): Int {
        val newCount = prefs.getInt(KEY_LIVE_ROUTINES_COMPLETED, 0) + 1
        prefs.edit().putInt(KEY_LIVE_ROUTINES_COMPLETED, newCount).apply()
        val earnedXp = awardXp(40, "Routine Completed")
        _momentumState.value = loadMomentumState()
        return earnedXp
    }

    fun clearShieldNotice() {
        prefs.edit().putInt(KEY_LAST_SHIELD_GAP_DAYS, 0).apply()
        _momentumState.value = loadMomentumState()
    }

    fun resetGamificationData() {
        val todayStr = LocalDate.now().toString()
        prefs.edit()
            .putInt(KEY_TOTAL_XP, 0)
            .putInt(KEY_STREAK_DAYS, 1)
            .putInt(KEY_BEST_STREAK_DAYS, 1)
            .putInt(KEY_STREAK_SHIELDS, 2)
            .putInt(KEY_XP_SHIELD_PROGRESS, 0)
            .putInt(KEY_LAST_SHIELD_GAP_DAYS, 0)
            .putInt(KEY_PHOENIX_COUNT, 0)
            .putInt(KEY_LIVE_ROUTINES_COMPLETED, 0)
            .putInt(KEY_COMBO_FLASK_TIER, 0)
            .putInt(KEY_COMBO_COUNT_TODAY, 0)
            .putLong(KEY_COMBO_EXPIRES_AT, 0L)
            .putString(KEY_LAST_ACTIVE_DATE, todayStr)
            .remove(KEY_TOP_THREE_DATE)
            .remove(KEY_TOP_THREE_IDS)
            .remove(KEY_MORNING_PLAN_DONE_DATE)
            .remove(KEY_TOP_THREE_BONUS_DATE)
            .remove(KEY_EVENING_REVIEW_DONE_DATE)
            .remove(KEY_MOOD_DATE)
            .remove(KEY_TODAY_MOOD)
            .remove(KEY_DAILY_XP_HISTORY)
            .remove(KEY_SHIELD_USED_DATES)
            .apply()
        _latestXpGainEvent.value = null
        _momentumState.value = loadMomentumState()
    }

    fun setUserName(name: String) {
        val trimmed = name.trim()
        _userName.value = trimmed
        prefs.edit().putString(KEY_USER_NAME, trimmed).apply()
    }

    fun setUserEmail(email: String) {
        val trimmed = email.trim()
        _userEmail.value = trimmed
        prefs.edit().putString(KEY_USER_EMAIL, trimmed).apply()
    }

    fun completeOnboarding(name: String, email: String = _userEmail.value) {
        val trimmed = name.trim().ifBlank { "Alex" }
        val trimmedEmail = email.trim()
        _userName.value = trimmed
        _userEmail.value = trimmedEmail
        _hasCompletedOnboarding.value = true
        _hasCompletedPersonalizationSetup.value = true
        prefs.edit()
            .putString(KEY_USER_NAME, trimmed)
            .putString(KEY_USER_EMAIL, trimmedEmail)
            .putBoolean(KEY_ONBOARDING_COMPLETED, true)
            .putBoolean(KEY_PERSONALIZATION_SETUP_COMPLETED, true)
            .apply()
    }

    fun reopenPersonalizationSetup() {
        _hasCompletedPersonalizationSetup.value = false
        prefs.edit()
            .putBoolean(KEY_PERSONALIZATION_SETUP_COMPLETED, false)
            .apply()
    }

    fun logout() {
        _hasCompletedOnboarding.value = false
        _hasCompletedPersonalizationSetup.value = false
        prefs.edit()
            .putBoolean(KEY_ONBOARDING_COMPLETED, false)
            .putBoolean(KEY_PERSONALIZATION_SETUP_COMPLETED, false)
            .apply()
    }

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun setSoundAndHapticsEnabled(enabled: Boolean) {
        _soundAndHapticsEnabled.value = enabled
        prefs.edit().putBoolean(KEY_SOUND_HAPTICS_ENABLED, enabled).apply()
    }

    fun setFocusTimerDurations(
        focusMinutes: Int,
        shortBreakMinutes: Int,
        longBreakMinutes: Int
    ) {
        val f = focusMinutes.coerceIn(1, 240)
        val sb = shortBreakMinutes.coerceIn(1, 60)
        val lb = longBreakMinutes.coerceIn(1, 90)
        _focusDurationMinutes.value = f
        _shortBreakDurationMinutes.value = sb
        _longBreakDurationMinutes.value = lb
        prefs.edit()
            .putInt(KEY_FOCUS_DURATION_MINS, f)
            .putInt(KEY_SHORT_BREAK_MINS, sb)
            .putInt(KEY_LONG_BREAK_MINS, lb)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "habitlane_user_prefs"
        private const val KEY_USER_NAME = "key_user_name"
        private const val KEY_USER_EMAIL = "key_user_email"
        private const val KEY_ONBOARDING_COMPLETED = "key_onboarding_login_v2_completed"
        private const val KEY_PERSONALIZATION_SETUP_COMPLETED = "key_personalization_setup_v3_completed"
        private const val KEY_THEME_MODE = "key_theme_mode"
        private const val KEY_SOUND_HAPTICS_ENABLED = "key_sound_haptics_enabled"
        private const val KEY_FOCUS_DURATION_MINS = "key_focus_duration_mins"
        private const val KEY_SHORT_BREAK_MINS = "key_short_break_mins"
        private const val KEY_LONG_BREAK_MINS = "key_long_break_mins"

        private const val KEY_TOTAL_XP = "key_total_xp"
        private const val KEY_STREAK_DAYS = "key_streak_days"
        private const val KEY_BEST_STREAK_DAYS = "key_best_streak_days"
        private const val KEY_STREAK_SHIELDS = "key_streak_shields"
        private const val KEY_XP_SHIELD_PROGRESS = "key_xp_shield_progress"
        private const val KEY_LAST_ACTIVE_DATE = "key_last_active_date"
        private const val KEY_LAST_SHIELD_GAP_DAYS = "key_last_shield_gap_days"
        private const val KEY_PHOENIX_COUNT = "key_phoenix_count"
        private const val KEY_LIVE_ROUTINES_COMPLETED = "key_live_routines_completed"
        private const val KEY_TOP_THREE_DATE = "key_top_three_date"
        private const val KEY_TOP_THREE_IDS = "key_top_three_ids"
        private const val KEY_MORNING_PLAN_DONE_DATE = "key_morning_plan_done_date"
        private const val KEY_TOP_THREE_BONUS_DATE = "key_top_three_bonus_date"
        private const val KEY_EVENING_REVIEW_DONE_DATE = "key_evening_review_done_date"
        private const val KEY_MOOD_DATE = "key_mood_date"
        private const val KEY_TODAY_MOOD = "key_today_mood"
        private const val KEY_DAILY_XP_HISTORY = "key_daily_xp_history"
        private const val KEY_SHIELD_USED_DATES = "key_shield_used_dates"
        private const val KEY_COMBO_FLASK_TIER = "key_combo_flask_tier"
        private const val KEY_COMBO_COUNT_DATE = "key_combo_count_date"
        private const val KEY_COMBO_COUNT_TODAY = "key_combo_count_today"
        private const val KEY_COMBO_EXPIRES_AT = "key_combo_expires_at"
        private const val KEY_FOCUS_ARCHETYPE = "key_focus_archetype"
        private const val KEY_DAILY_TASK_GOAL = "key_daily_task_goal"
        private const val KEY_WAKE_UP_TIME = "key_wake_up_time"

        @Volatile
        private var instance: UserPreferencesManager? = null

        fun getInstance(context: Context): UserPreferencesManager {
            return instance ?: synchronized(this) {
                instance ?: UserPreferencesManager(context).also { instance = it }
            }
        }
    }
}
