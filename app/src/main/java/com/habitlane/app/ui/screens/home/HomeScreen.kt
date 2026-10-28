package com.habitlane.app.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.data.local.UserPreferencesManager
import com.habitlane.app.data.local.XpGainRewardEvent
import com.habitlane.app.data.local.entity.Habit
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TimeBlock
import com.habitlane.app.data.repository.DailyQuotesRepository
import com.habitlane.app.service.calendar.rememberCalendarPermissionLauncher
import com.habitlane.app.ui.components.CreateHabitSheet
import com.habitlane.app.ui.components.CreateRoutineSheet
import com.habitlane.app.ui.components.CreateTimeBlockSheet
import com.habitlane.app.ui.components.DailyQuoteHomeCard
import com.habitlane.app.ui.components.DailyQuoteModal
import com.habitlane.app.ui.components.EditHabitSheet
import com.habitlane.app.ui.components.EditTaskSheet
import com.habitlane.app.ui.components.EditTimeBlockSheet
import com.habitlane.app.ui.components.EveningReviewSheet
import com.habitlane.app.ui.components.FixedBlockTimelineCard
import com.habitlane.app.ui.components.GoogleQuickAddSheet
import com.habitlane.app.ui.components.HabitLaneLogoBadge
import com.habitlane.app.ui.components.HabitTimelineRow
import com.habitlane.app.ui.components.MorningRolloverCard
import com.habitlane.app.ui.components.MorningTopThreeSheet
import com.habitlane.app.ui.components.ObsidianBentoStatCard
import com.habitlane.app.ui.components.ObsidianGlassIconButton
import com.habitlane.app.ui.components.ObsidianTopStageBox
import com.habitlane.app.ui.components.QuickAddMenuSheet
import com.habitlane.app.ui.components.RoutineItemData
import com.habitlane.app.ui.components.RoutineTimelineRow
import com.habitlane.app.ui.components.SettingsSheet
import com.habitlane.app.ui.components.SwipeToDeleteRow
import com.habitlane.app.ui.components.TaskTimelineCard
import com.habitlane.app.ui.components.TimelineEntry
import com.habitlane.app.ui.components.XpElixirCelebrationModal
import com.habitlane.app.ui.screens.care.AddMedicationSheet
import com.habitlane.app.ui.screens.care.MorningMedsStrip
import com.habitlane.app.ui.screens.onboarding.PostSignInSetupWizard
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.WarmSunsetOrange
import com.habitlane.app.ui.util.SoundManager
import kotlinx.coroutines.launch
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.graphics.graphicsLayer
import com.habitlane.app.ui.components.springPressScale
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

private val homeDateHeaderFormatter = DateTimeFormatter.ofPattern("EEE, MMM d")

private enum class HomeStreamFilter(val label: String) {
    TODO("To Do"),
    IN_PROGRESS("Scheduled"),
    DONE("Completed"),
    ALL("All")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
    onRoutineClick: (RoutineItemData) -> Unit = {},
    onNavigateToInsights: () -> Unit = {},
    onOpenQuickAdd: () -> Unit = {},
    onFocusTask: (TaskItem) -> Unit = {},
    onOpenVoiceAssistant: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val soundManager = remember { SoundManager.getInstance(context) }

    val today = remember { LocalDate.now() }
    val weekDays = remember {
        val startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        (0..6).map { startOfWeek.plusDays(it.toLong()) }
    }

    // Daily Quote state — starts from the first quote (#1) and supports swiping & liked-only view
    var currentQuoteIndex by remember {
        mutableIntStateOf(0)
    }
    val currentQuote = remember(currentQuoteIndex) {
        DailyQuotesRepository.getQuoteByIndex(currentQuoteIndex)
    }
    var showDailyQuoteModal by remember {
        mutableStateOf(DailyQuotesRepository.shouldAutoShowDailyQuoteToday(context, today))
    }
    var openQuoteModalLikedOnly by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(showDailyQuoteModal) {
        if (showDailyQuoteModal) {
            DailyQuotesRepository.markDailyQuoteShownToday(context, today)
        }
    }

    val requestCalendarPermission = rememberCalendarPermissionLauncher { isGranted ->
        if (isGranted) {
            viewModel.syncGoogleCalendar()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Calendar permission required to sync external events.")
            }
        }
    }

    var showQuickAddMenu by remember { mutableStateOf(false) }
    var showAddTaskSheet by remember { mutableStateOf(false) }
    var showCreateTimeBlockSheet by remember { mutableStateOf(false) }
    var showCreateRoutineSheet by remember { mutableStateOf(false) }
    var showCreateHabitSheet by remember { mutableStateOf(false) }
    var showAddMedicationSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showShiftMenu by remember { mutableStateOf(false) }
    var showMorningTopThreeSheet by remember { mutableStateOf(false) }
    var showEveningReviewSheet by remember { mutableStateOf(false) }
    var showXpElixirPreviewModal by remember { mutableStateOf(false) }
    var showPersonalizeWizardDialog by remember { mutableStateOf(false) }
    var selectedStreamFilter by remember { mutableStateOf(HomeStreamFilter.ALL) }
    val userPrefs = remember { UserPreferencesManager.getInstance(context) }

    var editingTask by remember { mutableStateOf<TaskItem?>(null) }
    var editingTimeBlock by remember { mutableStateOf<TimeBlock?>(null) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }

    LaunchedEffect(uiState.syncMessage) {
        uiState.syncMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSyncMessage()
        }
    }

    if (showDailyQuoteModal) {
        DailyQuoteModal(
            initialQuoteIndex = currentQuoteIndex,
            initialShowLikedOnly = openQuoteModalLikedOnly,
            onDismiss = {
                showDailyQuoteModal = false
                openQuoteModalLikedOnly = false
            },
            onQuoteIndexChanged = { currentQuoteIndex = it }
        )
    }

    if (showXpElixirPreviewModal) {
        val levelInfo = uiState.momentum.levelInfo
        val activeTier = uiState.momentum.activeFlaskTier.coerceIn(1, 3)
        val previewMultiplier = when (activeTier) {
            3 -> 3.0f
            2 -> 2.0f
            else -> 1.5f
        }
        XpElixirCelebrationModal(
            event = XpGainRewardEvent(
                xpEarned = (25 * previewMultiplier).toInt(),
                baseXp = 25,
                multiplier = previewMultiplier,
                flaskTier = activeTier,
                comboCountToday = uiState.momentum.comboCountToday,
                sourceTitle = "Task & Timer +XP Multiplier",
                previousLevel = levelInfo.level,
                newLevelInfo = levelInfo,
                boostExpiresAtMillis = System.currentTimeMillis() + 30 * 60_000L
            ),
            onDismiss = { showXpElixirPreviewModal = false }
        )
    }

    if (showPersonalizeWizardDialog) {
        Dialog(
            onDismissRequest = { showPersonalizeWizardDialog = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            PostSignInSetupWizard(
                initialName = uiState.userName,
                onCompleteSetup = { finalName, archetype, focusDurationMins, dailyGoal, wakeUp, includeRoutineTemplates, initialMedicines ->
                    userPrefs.saveSetupWizardPreferences(
                        name = finalName,
                        focusArchetype = archetype,
                        focusDurationMins = focusDurationMins,
                        dailyTaskGoal = dailyGoal,
                        wakeUpTime = wakeUp
                    )
                    initialMedicines.forEach { med ->
                        viewModel.addMedication(
                            name = med.name,
                            dosage = med.dosage,
                            frequencyType = com.habitlane.app.data.local.entity.FrequencyType.DAILY,
                            timesPerDay = 1,
                            doseTimes = listOf(med.doseTime),
                            intervalDays = null,
                            guidance = med.guidance
                        )
                    }
                    if (includeRoutineTemplates) {
                        viewModel.seedDefaultData()
                    }
                    showPersonalizeWizardDialog = false
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            "Updated plan for $finalName • $dailyGoal tasks/day"
                        )
                    }
                }
            )
        }
    }

    if (showSettingsSheet) {
        SettingsSheet(
            userName = uiState.userName,
            themeMode = uiState.themeMode,
            soundAndHapticsEnabled = uiState.soundAndHapticsEnabled,
            onUpdateUserName = { viewModel.updateUserName(it) },
            onUpdateThemeMode = { viewModel.updateThemeMode(it) },
            onUpdateSoundAndHaptics = { viewModel.updateSoundAndHaptics(it) },
            onResetAndWipeAllData = {
                viewModel.wipeAllData()
                showSettingsSheet = false
            },
            onOpenSetupWizard = {
                showSettingsSheet = false
                showPersonalizeWizardDialog = true
            },
            onLogout = {
                showSettingsSheet = false
                viewModel.logout()
            },
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showMorningTopThreeSheet) {
        MorningTopThreeSheet(
            todayTasks = uiState.todayTasks,
            initialSelectedIds = uiState.momentum.topThreeTaskIds,
            onQuickCreateTask = { title ->
                viewModel.quickAddTask(title = title, durationMinutes = 30, priority = 2)
            },
            onLockInTopThree = { pickedIds ->
                if (uiState.soundAndHapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    soundManager.playCompleteChime()
                }
                viewModel.lockInMorningTopThree(pickedIds)
                showMorningTopThreeSheet = false
            },
            onDismiss = { showMorningTopThreeSheet = false }
        )
    }

    if (showEveningReviewSheet) {
        val todayStr = remember { LocalDate.now().toString() }
        val todayXp = uiState.momentum.dailyXpHistory[todayStr] ?: 0
        val completedCount = uiState.todayTasks.count { it.isCompleted }
        val unfinishedCount = uiState.todayTasks.count { !it.isCompleted }

        EveningReviewSheet(
            completedTasksCount = completedCount,
            unfinishedTasksCount = unfinishedCount,
            todayXpEarned = todayXp,
            initialMood = uiState.momentum.todayMood,
            onCompleteReview = { mood, rolloverToTomorrow ->
                if (uiState.soundAndHapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    soundManager.playCompleteChime()
                }
                viewModel.completeEveningReview(mood, rolloverToTomorrow)
                showEveningReviewSheet = false
            },
            onDismiss = { showEveningReviewSheet = false }
        )
    }

    editingTask?.let { task ->
        EditTaskSheet(
            task = task,
            onDismiss = { editingTask = null },
            onSave = { updated ->
                viewModel.updateTask(updated)
                editingTask = null
            },
            onDelete = { toDelete ->
                editingTask = null
                viewModel.deleteTask(toDelete)
                scope.launch {
                    val res = snackbarHostState.showSnackbar(
                        message = "Deleted \"${toDelete.title}\"",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Short
                    )
                    if (res == SnackbarResult.ActionPerformed) {
                        viewModel.restoreTask(toDelete)
                    }
                }
            },
            onStartFocus = { updatedTask ->
                onFocusTask(updatedTask)
            }
        )
    }

    editingTimeBlock?.let { block ->
        EditTimeBlockSheet(
            timeBlock = block,
            onDismiss = { editingTimeBlock = null },
            onSave = { updated ->
                viewModel.updateTimeBlock(updated)
                editingTimeBlock = null
            },
            onDelete = { toDelete ->
                editingTimeBlock = null
                viewModel.deleteTimeBlock(toDelete)
                scope.launch {
                    val res = snackbarHostState.showSnackbar(
                        message = "Deleted \"${toDelete.title}\"",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Short
                    )
                    if (res == SnackbarResult.ActionPerformed) {
                        viewModel.restoreTimeBlock(toDelete)
                    }
                }
            }
        )
    }

    editingHabit?.let { habit ->
        EditHabitSheet(
            habit = habit,
            onDismiss = { editingHabit = null },
            onSave = { updated ->
                viewModel.updateHabit(updated)
                editingHabit = null
            },
            onDelete = { toDelete ->
                editingHabit = null
                viewModel.deleteHabit(toDelete)
                scope.launch {
                    val res = snackbarHostState.showSnackbar(
                        message = "Deleted \"${toDelete.title}\"",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Short
                    )
                    if (res == SnackbarResult.ActionPerformed) {
                        viewModel.restoreHabit(toDelete)
                    }
                }
            }
        )
    }

    val totalTasksCount = uiState.todayTasks.size
    val completedTasksCount = uiState.todayTasks.count { it.isCompleted }
    val pendingTasksCount = (totalTasksCount - completedTasksCount).coerceAtLeast(0)
    val scheduledBlocksCount = uiState.timelineEntries.count { it is TimelineEntry.BlockEntry || it is TimelineEntry.RoutineEntry }

    val filteredTimelineEntries = remember(uiState.timelineEntries, selectedStreamFilter) {
        when (selectedStreamFilter) {
            HomeStreamFilter.ALL -> uiState.timelineEntries
            HomeStreamFilter.TODO -> uiState.timelineEntries.filter { entry ->
                when (entry) {
                    is TimelineEntry.TaskEntry -> !entry.task.isCompleted
                    is TimelineEntry.HabitEntry -> !entry.isCompleted
                    is TimelineEntry.RoutineEntry -> entry.routine.completedSteps < entry.routine.totalSteps || entry.routine.totalSteps == 0
                    is TimelineEntry.BlockEntry -> false
                }
            }
            HomeStreamFilter.IN_PROGRESS -> uiState.timelineEntries.filter { entry ->
                when (entry) {
                    is TimelineEntry.TaskEntry -> !entry.task.isCompleted && entry.task.scheduledTime != null
                    is TimelineEntry.BlockEntry -> true
                    is TimelineEntry.RoutineEntry -> true
                    is TimelineEntry.HabitEntry -> !entry.isCompleted
                }
            }
            HomeStreamFilter.DONE -> uiState.timelineEntries.filter { entry ->
                when (entry) {
                    is TimelineEntry.TaskEntry -> entry.task.isCompleted
                    is TimelineEntry.HabitEntry -> entry.isCompleted
                    is TimelineEntry.RoutineEntry -> entry.routine.totalSteps > 0 && entry.routine.completedSteps >= entry.routine.totalSteps
                    is TimelineEntry.BlockEntry -> false
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 148.dp)
        ) {
            // ── 1. Architectural Obsidian Top Stage + 2x2 Glassmorphic Bento Grid + Curved White Sheet Lip ──
            item(key = "home_obsidian_top_stage") {
                val displayName = remember(uiState.userName) {
                    uiState.userName.trim().ifBlank { "Friend" }
                }
                val levelInfo = uiState.momentum.levelInfo
                val comboToday = uiState.momentum.comboCountToday
                val activeMultiplierLabel = when {
                    comboToday >= 4 -> "x3.0 XP"
                    comboToday == 3 -> "x2.0 XP"
                    comboToday == 2 -> "x1.5 XP"
                    else -> "x1.5 Next"
                }

                ObsidianTopStageBox(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            // Top Header Row: Avatar/Logo + "Welcome back / Name" on Left | Smoky Glass Action Buttons on Right
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    HabitLaneLogoBadge(
                                        size = 44.dp,
                                        cornerRadius = 22.dp,
                                        modifier = Modifier.clickable { onNavigateToInsights() }
                                    )

                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Welcome back",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.5.sp
                                            ),
                                            color = TextMutedSlate
                                        )
                                        Text(
                                            text = displayName,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 21.sp,
                                                letterSpacing = (-0.4).sp
                                            ),
                                            color = DeepInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Calendar Sync Light Tactile Button
                                    if (uiState.isSyncingCalendar) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(Color.White),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = DeepInk
                                            )
                                        }
                                    } else {
                                        ObsidianGlassIconButton(
                                            icon = Icons.Default.CalendarMonth,
                                            contentDescription = "Sync Calendar",
                                            onClick = { requestCalendarPermission() }
                                        )
                                    }

                                    // Voice AI Tactile Button
                                    ObsidianGlassIconButton(
                                        icon = Icons.Default.Mic,
                                        contentDescription = "Voice AI",
                                        onClick = { onOpenVoiceAssistant() }
                                    )

                                    // Profile & Settings Tactile Button
                                    ObsidianGlassIconButton(
                                        icon = Icons.Default.Person,
                                        contentDescription = "Profile & Settings",
                                        onClick = { showSettingsSheet = true }
                                    )
                                }
                            }

                            // 2x2 Light Bento Grid with Subtle Accent Icon Badges
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    ObsidianBentoStatCard(
                                        icon = Icons.Default.ListAlt,
                                        label = "Total",
                                        metricValue = "$totalTasksCount",
                                        metricUnit = if (totalTasksCount == 1) "Task" else "Tasks",
                                        onClick = { showAddTaskSheet = true },
                                        modifier = Modifier.weight(1f)
                                    )

                                    ObsidianBentoStatCard(
                                        icon = Icons.Default.CheckCircleOutline,
                                        label = "Completed",
                                        metricValue = "$completedTasksCount",
                                        metricUnit = "Done • ${uiState.completionPercentage}%",
                                        onClick = { onNavigateToInsights() },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    ObsidianBentoStatCard(
                                        icon = Icons.Default.LocalFireDepartment,
                                        label = "Streak",
                                        metricValue = "${uiState.momentum.streakDays}",
                                        metricUnit = if (uiState.momentum.streakDays == 1) "Day" else "Days",
                                        onClick = { showMorningTopThreeSheet = true },
                                        modifier = Modifier.weight(1f)
                                    )

                                    ObsidianBentoStatCard(
                                        icon = Icons.Default.Bolt,
                                        label = "Level ${levelInfo.level}",
                                        metricValue = "${uiState.momentum.totalXp}",
                                        metricUnit = activeMultiplierLabel,
                                        onClick = { showXpElixirPreviewModal = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // Soft White Ritual & +30m Shift Strip
                            val isEvening = remember { LocalTime.now().hour >= 18 }
                            val topThreeCount = uiState.momentum.topThreeTaskIds.size
                            val ritualText = when {
                                isEvening && !uiState.momentum.isEveningReviewDoneToday ->
                                    "Evening reflection • Log today's mood"
                                topThreeCount > 0 ->
                                    "Top-$topThreeCount priorities locked in today"
                                else ->
                                    "Lock in your Top-3 priorities for today"
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, Color(0xFFE6E9F0)),
                                    shadowElevation = 0.5.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            if (isEvening && !uiState.momentum.isEveningReviewDoneToday) {
                                                showEveningReviewSheet = true
                                            } else {
                                                showMorningTopThreeSheet = true
                                            }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = if (isEvening) Icons.Default.NightlightRound else Icons.Default.WbSunny,
                                                contentDescription = null,
                                                tint = Color(0xFFF07855),
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = ritualText,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 11.5.sp
                                                ),
                                                color = DeepInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = TextMutedSlate,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }

                                // +30m Shift Schedule Pill
                                Box {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, Color(0xFFE6E9F0)),
                                        shadowElevation = 0.5.dp,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable { showShiftMenu = true }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Schedule,
                                                contentDescription = "Shift Schedule",
                                                tint = TextMutedSlate,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "+30m",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.sp
                                                ),
                                                color = DeepInk
                                            )
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = showShiftMenu,
                                        onDismissRequest = { showShiftMenu = false },
                                        modifier = Modifier.background(Color.White)
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("+30 Minutes", fontWeight = FontWeight.Medium, color = DeepInk) },
                                            onClick = {
                                                showShiftMenu = false
                                                viewModel.shiftDay(30)
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("+1 Hour", fontWeight = FontWeight.Medium, color = DeepInk) },
                                            onClick = {
                                                showShiftMenu = false
                                                viewModel.shiftDay(60)
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Curved White Bottom Sheet Top Lip (`RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)`)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                            color = Color.White
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 20.dp, bottom = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                // Soft Tonal 7-Day Week Container with Coral Accent Active Circle (Inspired by Image 7)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp),
                                    shape = RoundedCornerShape(24.dp),
                                    color = Color(0xFFF7F8FB),
                                    border = BorderStroke(1.dp, Color(0xFFECEEF3))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        weekDays.forEach { date ->
                                            val isSelected = date == uiState.selectedDate
                                            val isToday = date == today
                                            val dayInteractionSource = remember(date) { MutableInteractionSource() }
                                            val dayLabel = remember(date) {
                                                date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(1)
                                            }
                                            val circleBgColor by animateColorAsState(
                                                targetValue = when {
                                                    isSelected -> Color(0xFFF07855)
                                                    isToday -> Color(0xFFEBEEF4)
                                                    else -> Color.Transparent
                                                },
                                                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                                                label = "homeDayCircleBg"
                                            )
                                            val circleScale by animateFloatAsState(
                                                targetValue = if (isSelected) 1.05f else 1f,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessMedium
                                                ),
                                                label = "homeDayCircleScale"
                                            )

                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .springPressScale(interactionSource = dayInteractionSource, pressedScale = 0.88f)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .clickable(
                                                        interactionSource = dayInteractionSource,
                                                        indication = null
                                                    ) { viewModel.selectDate(date) }
                                                    .padding(vertical = 2.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = dayLabel,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 12.sp
                                                    ),
                                                    color = if (isSelected) DeepInk else TextMutedSlate
                                                )

                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .graphicsLayer {
                                                            scaleX = circleScale
                                                            scaleY = circleScale
                                                        }
                                                        .clip(CircleShape)
                                                        .background(circleBgColor),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = date.dayOfMonth.toString(),
                                                        style = MaterialTheme.typography.labelLarge.copy(
                                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                                            fontSize = 13.5.sp
                                                        ),
                                                        color = if (isSelected) Color.White else DeepInk
                                                    )
                                                }

                                                // Subtle Coral Indicator Dot (inspired by Image 7)
                                                Box(
                                                    modifier = Modifier
                                                        .size(3.5.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isSelected || isToday) Color(0xFFF07855) else Color.Transparent
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }

                                // "Today's Task" Editorial Header + "See all" Action
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val sectionTitle = remember(uiState.selectedDate, today) {
                                            if (uiState.selectedDate == today) {
                                                "Today's Task"
                                            } else {
                                                "${uiState.selectedDate.format(homeDateHeaderFormatter)} Task"
                                            }
                                        }
                                        Text(
                                            text = sectionTitle,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 19.sp,
                                                letterSpacing = (-0.25).sp
                                            ),
                                            color = DeepInk
                                        )

                                        Text(
                                            text = if (selectedStreamFilter == HomeStreamFilter.ALL) "+ Add Task" else "See all",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.sp
                                            ),
                                            color = TextMutedSlate,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable {
                                                    if (selectedStreamFilter == HomeStreamFilter.ALL) {
                                                        showAddTaskSheet = true
                                                    } else {
                                                        selectedStreamFilter = HomeStreamFilter.ALL
                                                    }
                                                }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    // Compact Status Filter Pills
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val filterSpecs = listOf(
                                            Triple(HomeStreamFilter.ALL, "All", uiState.timelineEntries.size),
                                            Triple(HomeStreamFilter.TODO, "To Do", pendingTasksCount),
                                            Triple(HomeStreamFilter.IN_PROGRESS, "Scheduled", scheduledBlocksCount + pendingTasksCount),
                                            Triple(HomeStreamFilter.DONE, "Completed", completedTasksCount)
                                        )
                                        filterSpecs.forEach { (filter, label, count) ->
                                            val isSelected = selectedStreamFilter == filter
                                            val pillInteractionSource = remember(filter) { MutableInteractionSource() }
                                            val pillBg by animateColorAsState(
                                                targetValue = if (isSelected) DeepInk else Color(0xFFF3F4F7),
                                                animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing),
                                                label = "homeFilterPillBg"
                                            )
                                            Surface(
                                                shape = CircleShape,
                                                color = pillBg,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (isSelected) DeepInk else Color(0xFFE5E8EF)
                                                ),
                                                modifier = Modifier
                                                    .springPressScale(interactionSource = pillInteractionSource, pressedScale = 0.93f)
                                                    .clip(CircleShape)
                                                    .clickable(
                                                        interactionSource = pillInteractionSource,
                                                        indication = null
                                                    ) { selectedStreamFilter = filter }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 12.sp
                                                        ),
                                                        color = if (isSelected) Color.White else DeepInk
                                                    )
                                                    Text(
                                                        text = "$count",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 11.sp
                                                        ),
                                                        color = if (isSelected) Color.White.copy(alpha = 0.78f) else TextMutedSlate
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Morning Rollover Card (if unfinished tasks from yesterday exist)
            if (uiState.showRolloverCard) {
                item(key = "morning_rollover_card") {
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                        MorningRolloverCard(
                            itemCount = uiState.yesterdayUnfinishedTasks.size,
                            onRollIntoToday = {
                                if (uiState.soundAndHapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                viewModel.rollYesterdayTasksIntoToday()
                            },
                            onMoveToBacklog = {
                                if (uiState.soundAndHapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                viewModel.moveYesterdayTasksToBacklog()
                            },
                            onDismiss = {
                                viewModel.dismissRolloverCard()
                            }
                        )
                    }
                }
            }

            // ── 2. Editorial Multi-Tier Task, Block, Routine & Habit Cards inside the White Sheet ──
            if (filteredTimelineEntries.isEmpty()) {
                item(key = "stream_empty") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFFF4F5F8),
                        border = BorderStroke(1.dp, Color(0xFFE6E8EE))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 28.dp, vertical = 38.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Your schedule is clear today. Tap + or the Voice AI mic to add a task.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.5.sp,
                                    lineHeight = 21.sp
                                ),
                                color = TextMutedSlate,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(
                    items = filteredTimelineEntries,
                    key = { entry ->
                        when (entry) {
                            is TimelineEntry.BlockEntry -> "block_${entry.timeBlock.id}_${entry.timeBlock.startTimestamp}"
                            is TimelineEntry.TaskEntry -> "task_${entry.task.id}"
                            is TimelineEntry.RoutineEntry -> "routine_${entry.routine.id}_${entry.scheduledTimestamp}"
                            is TimelineEntry.HabitEntry -> "habit_${entry.habit.id}_${entry.scheduledTimestamp}"
                        }
                    },
                    contentType = { it.javaClass.simpleName }
                ) { entry ->
                    val itemModifier = Modifier.animateItem(
                        fadeInSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing),
                        fadeOutSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
                        placementSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                    when (entry) {
                        is TimelineEntry.TaskEntry -> {
                            SwipeToDeleteRow(
                                modifier = itemModifier,
                                onDelete = {
                                    val deleted = entry.task
                                    viewModel.deleteTask(deleted)
                                    scope.launch {
                                        val res = snackbarHostState.showSnackbar(
                                            message = "Deleted \"${deleted.title}\"",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (res == SnackbarResult.ActionPerformed) {
                                            viewModel.restoreTask(deleted)
                                        }
                                    }
                                }
                            ) {
                                TaskTimelineCard(
                                    task = entry.task,
                                    isTopThree = entry.task.id in uiState.momentum.topThreeTaskIds,
                                    onToggle = {
                                        if (uiState.soundAndHapticsEnabled) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            soundManager.playCheckClick()
                                        }
                                        viewModel.toggleTask(entry.task)
                                    },
                                    onClick = { editingTask = entry.task },
                                    onStartFocus = { onFocusTask(entry.task) }
                                )
                            }
                        }

                        is TimelineEntry.BlockEntry -> {
                            SwipeToDeleteRow(
                                modifier = itemModifier,
                                onDelete = {
                                    val deleted = entry.timeBlock
                                    viewModel.deleteTimeBlock(deleted)
                                    scope.launch {
                                        val res = snackbarHostState.showSnackbar(
                                            message = "Deleted \"${deleted.title}\"",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (res == SnackbarResult.ActionPerformed) {
                                            viewModel.restoreTimeBlock(deleted)
                                        }
                                    }
                                }
                            ) {
                                FixedBlockTimelineCard(
                                    timeBlock = entry.timeBlock,
                                    onClick = { editingTimeBlock = entry.timeBlock }
                                )
                            }
                        }

                        is TimelineEntry.RoutineEntry -> {
                            SwipeToDeleteRow(
                                modifier = itemModifier,
                                onDelete = {
                                    viewModel.deleteRoutine(entry.routine.routineIdLong)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Routine \"${entry.routine.title}\" removed")
                                    }
                                }
                            ) {
                                RoutineTimelineRow(
                                    routine = entry.routine,
                                    scheduledTimestamp = entry.scheduledTimestamp,
                                    onClick = { onRoutineClick(entry.routine) }
                                )
                            }
                        }

                        is TimelineEntry.HabitEntry -> {
                            SwipeToDeleteRow(
                                modifier = itemModifier,
                                onDelete = {
                                    val deleted = entry.habit
                                    viewModel.deleteHabit(deleted)
                                    scope.launch {
                                        val res = snackbarHostState.showSnackbar(
                                            message = "Deleted \"${deleted.title}\"",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (res == SnackbarResult.ActionPerformed) {
                                            viewModel.restoreHabit(deleted)
                                        }
                                    }
                                }
                            ) {
                                HabitTimelineRow(
                                    habit = entry.habit,
                                    isCompleted = entry.isCompleted,
                                    onToggle = {
                                        if (uiState.soundAndHapticsEnabled) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            soundManager.playCheckClick()
                                        }
                                        viewModel.toggleHabit(entry.habit)
                                    },
                                    onClick = { editingHabit = entry.habit }
                                )
                            }
                        }
                    }
                }
            }

            // ── 3. Subtle Care & Supplements Horizontal Strip ────────────────
            item(key = "morning_meds_strip") {
                Box(modifier = Modifier.padding(top = 14.dp)) {
                    MorningMedsStrip(
                        careStatuses = uiState.careStatuses,
                        onToggleMedication = { protocolId ->
                            if (uiState.soundAndHapticsEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                soundManager.playCheckClick()
                            }
                            viewModel.toggleCare(protocolId)
                        },
                        onAddMedicationClick = { showAddMedicationSheet = true },
                        onDeleteMedication = { protocolId ->
                            viewModel.deleteMedication(protocolId)
                        }
                    )
                }
            }

            // ── 4. Motivational Quote Card (Starts from #1, Swipeable & Liked Filter) ──
            item(key = "daily_quote_home_card") {
                DailyQuoteHomeCard(
                    quote = currentQuote,
                    onOpenFullQuote = {
                        openQuoteModalLikedOnly = false
                        showDailyQuoteModal = true
                    },
                    onOpenLikedQuotes = {
                        openQuoteModalLikedOnly = true
                        showDailyQuoteModal = true
                    },
                    onPreviousQuote = {
                        currentQuoteIndex = if (currentQuoteIndex > 0) {
                            currentQuoteIndex - 1
                        } else {
                            DailyQuotesRepository.allQuotes.lastIndex
                        }
                    },
                    onNextQuote = {
                        currentQuoteIndex = (currentQuoteIndex + 1) % DailyQuotesRepository.allQuotes.size
                    },
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)
                )
            }
        }

        if (showQuickAddMenu) {
            QuickAddMenuSheet(
                onDismiss = { showQuickAddMenu = false },
                onSelectVoiceTask = {
                    showQuickAddMenu = false
                    onOpenVoiceAssistant()
                },
                onSelectTask = { showAddTaskSheet = true },
                onSelectTimeBlock = { showCreateTimeBlockSheet = true },
                onSelectRoutine = { showCreateRoutineSheet = true },
                onSelectHabit = { showCreateHabitSheet = true },
                onSelectMedication = { showAddMedicationSheet = true }
            )
        }

        if (showCreateHabitSheet) {
            CreateHabitSheet(
                onDismiss = { showCreateHabitSheet = false },
                onConfirm = { title, frequency, colorHex, _ ->
                    viewModel.addHabit(
                        title = title,
                        frequency = frequency,
                        colorHex = colorHex
                    )
                    showCreateHabitSheet = false
                }
            )
        }

        if (showAddMedicationSheet) {
            AddMedicationSheet(
                onDismiss = { showAddMedicationSheet = false },
                onSaveMedication = { name, dosage, frequencyType, timesPerDay, doseTimes, intervalDays, guidance ->
                    viewModel.addMedication(
                        name = name,
                        dosage = dosage,
                        frequencyType = frequencyType,
                        timesPerDay = timesPerDay,
                        doseTimes = doseTimes,
                        intervalDays = intervalDays,
                        guidance = guidance
                    )
                    showAddMedicationSheet = false
                }
            )
        }

        if (showCreateTimeBlockSheet) {
            CreateTimeBlockSheet(
                onDismiss = { showCreateTimeBlockSheet = false },
                onSave = { title, startHour, startMinute, durationMinutes, colorHex, category ->
                    viewModel.addTimeBlock(
                        title = title,
                        startHour = startHour,
                        startMinute = startMinute,
                        durationMinutes = durationMinutes,
                        colorHex = colorHex,
                        category = category
                    )
                    showCreateTimeBlockSheet = false
                }
            )
        }

        if (showCreateRoutineSheet) {
            CreateRoutineSheet(
                onDismiss = { showCreateRoutineSheet = false },
                onSave = { title, category, iconName, colorHex, steps ->
                    viewModel.createNewRoutine(
                        title = title,
                        category = category,
                        iconName = iconName,
                        colorHex = colorHex,
                        steps = steps
                    )
                    showCreateRoutineSheet = false
                }
            )
        }

        if (showAddTaskSheet) {
            GoogleQuickAddSheet(
                onDismiss = { showAddTaskSheet = false },
                onSaveTask = { title, durationMinutes, priority ->
                    viewModel.quickAddTask(
                        title = title,
                        durationMinutes = durationMinutes,
                        priority = priority
                    )
                    showAddTaskSheet = false
                }
            )
        }
    }
}
