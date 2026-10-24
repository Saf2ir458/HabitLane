package com.habitlane.app.ui.screens.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.habitlane.app.ui.theme.AmberGold
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.RoyalBlueAccent
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald
import com.habitlane.app.ui.theme.WarmSunsetOrange
import com.habitlane.app.ui.util.SoundManager
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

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
    val extendedColors = HabitLaneTheme.extendedColors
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

    // Daily Quote state — automatically shows 1 quote per day when opening the app
    var currentQuoteIndex by remember {
        mutableIntStateOf(DailyQuotesRepository.getIndexForDate(today))
    }
    val currentQuote = remember(currentQuoteIndex) {
        DailyQuotesRepository.getQuoteByIndex(currentQuoteIndex)
    }
    var showDailyQuoteModal by remember {
        mutableStateOf(DailyQuotesRepository.shouldAutoShowDailyQuoteToday(context, today))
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
            onDismiss = { showDailyQuoteModal = false }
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

    val animatedProgress by animateFloatAsState(
        targetValue = (uiState.completionPercentage / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "homeRingProgress"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(top = 14.dp, bottom = 146.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // ── 1. Top Greeting Bar + Big Inspiring Headline (Inspired by `image_893d531f.png`) ──
            item(key = "home_greeting_and_headline") {
                val greetingPrefix = remember {
                    val hour = LocalTime.now().hour
                    when {
                        hour < 12 -> "Good Morning"
                        hour < 17 -> "Good Afternoon"
                        else -> "Good Evening"
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Top Row: Avatar/Logo + Greeting/Name on Left | Voice AI + Quote + Profile on Right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HabitLaneLogoBadge(
                                size = 44.dp,
                                cornerRadius = 22.dp,
                                modifier = Modifier.clickable { onNavigateToInsights() }
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = greetingPrefix,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    ),
                                    color = DeepInk
                                )
                                Text(
                                    text = uiState.userName.ifBlank { "Olivia Reed" },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    ),
                                    color = TextMutedSlate
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Circular Voice AI Button (Warm Sunset Orange filled circle)
                            Surface(
                                shape = CircleShape,
                                color = WarmSunsetOrange,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .clickable { onOpenVoiceAssistant() }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = "Voice AI Task",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            // Circular Daily Quote Button (Opens Full-Screen Daily Quote Modal)
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                shadowElevation = 2.dp,
                                border = BorderStroke(0.8.dp, Color(0xFFECEFF5)),
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .clickable { showDailyQuoteModal = true }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.FormatQuote,
                                        contentDescription = "Daily Quote",
                                        tint = DeepInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            // Circular Profile & Settings Button
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                shadowElevation = 2.dp,
                                border = BorderStroke(0.8.dp, Color(0xFFECEFF5)),
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .clickable { showSettingsSheet = true }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Profile & Settings",
                                        tint = DeepInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Inspiring Display Title + Calendar/Shift Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "Let's Make\nToday Productive",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 28.sp,
                                lineHeight = 34.sp,
                                letterSpacing = (-0.6).sp
                            ),
                            color = DeepInk
                        )

                        // Clean White Pill Button (Inspired by `[📅 Calendar]` pill in `image_893d531f.png`)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White,
                            shadowElevation = 2.dp,
                            border = BorderStroke(0.8.dp, Color(0xFFECEFF5)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(enabled = !uiState.isSyncingCalendar) {
                                    requestCalendarPermission()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (uiState.isSyncingCalendar) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = WarmSunsetOrange
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = "Sync Calendar",
                                        tint = DeepInk,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = if (uiState.isSyncingCalendar) "Syncing" else "Calendar",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    color = DeepInk
                                )
                            }
                        }
                    }
                }
            }

            // ── 2. "Today's Progress" Card with Luminous Ring Gauge + 3 Stat Rows (Inspired by `image_893d531f.png`) ──
            item(key = "todays_progress_ring_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .clickable { onNavigateToInsights() },
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, Color(0xFFF3EFEA))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawWithCache {
                                val softWarmWash = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFFE5D4).copy(alpha = 0.55f),
                                        Color(0xFFFFF6F0).copy(alpha = 0.25f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * 0.25f, size.height * 0.55f),
                                    radius = size.maxDimension * 0.65f
                                )
                                onDrawBehind {
                                    drawRect(brush = softWarmWash)
                                }
                            }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Today's Progress",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    ),
                                    color = DeepInk
                                )

                                // Streak Badge
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = WarmSunsetOrange.copy(alpha = 0.12f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = WarmSunsetOrange,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "${uiState.momentum.streakDays}d Streak • ${uiState.dayCapacityHoursText}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            ),
                                            color = WarmSunsetOrange
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Left: Glowing Circular Ring Gauge with Inner Filled Orb (`72%`)
                                Box(
                                    modifier = Modifier.size(124.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val strokeWidth = 10.dp.toPx()
                                        val ringRadius = (size.minDimension - strokeWidth * 1.6f) / 2f
                                        val center = Offset(size.width / 2f, size.height / 2f)

                                        // Soft outer track ring
                                        drawCircle(
                                            color = Color(0xFFF3E8E2),
                                            radius = ringRadius,
                                            center = center,
                                            style = Stroke(width = strokeWidth)
                                        )

                                        // Active progress arc
                                        val sweepAngle = (animatedProgress * 360f).coerceAtLeast(12f)
                                        drawArc(
                                            brush = Brush.sweepGradient(
                                                colors = listOf(
                                                    WarmSunsetOrange,
                                                    AmberGold,
                                                    WarmSunsetOrange
                                                ),
                                                center = center
                                            ),
                                            startAngle = -90f,
                                            sweepAngle = sweepAngle,
                                            useCenter = false,
                                            topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                                            size = Size(ringRadius * 2f, ringRadius * 2f),
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                        )

                                        // Small glowing indicator dot on the arc tip
                                        val tipAngleRad = Math.toRadians((-90f + sweepAngle).toDouble())
                                        val dotX = center.x + (ringRadius * cos(tipAngleRad)).toFloat()
                                        val dotY = center.y + (ringRadius * sin(tipAngleRad)).toFloat()
                                        drawCircle(
                                            color = Color.White,
                                            radius = 6.dp.toPx(),
                                            center = Offset(dotX, dotY)
                                        )
                                        drawCircle(
                                            color = AmberGold,
                                            radius = 4.dp.toPx(),
                                            center = Offset(dotX, dotY)
                                        )

                                        // Inner luminous filled circle
                                        drawCircle(
                                            brush = Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xFFFF8F52),
                                                    WarmSunsetOrange
                                                ),
                                                start = Offset(0f, 0f),
                                                end = Offset(size.width, size.height)
                                            ),
                                            radius = ringRadius - strokeWidth * 1.05f,
                                            center = center
                                        )
                                    }

                                    Text(
                                        text = "${uiState.completionPercentage}%",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 22.sp
                                        ),
                                        color = Color.White
                                    )
                                }

                                // Right: 3 Clean Stat Breakdown Rows (`Total Task`, `Completed Task`, `Pending Task`)
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 24.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    HomeProgressStatItem(
                                        icon = Icons.Default.ListAlt,
                                        count = totalTasksCount,
                                        label = "Total Task",
                                        tint = WarmSunsetOrange
                                    )
                                    HomeProgressStatItem(
                                        icon = Icons.Default.CheckCircleOutline,
                                        count = completedTasksCount,
                                        label = "Completed Task",
                                        tint = VividEmerald
                                    )
                                    HomeProgressStatItem(
                                        icon = Icons.Default.PendingActions,
                                        count = pendingTasksCount,
                                        label = "Pending Task",
                                        tint = AmberGold
                                    )
                                }
                            }

                            // ── Warm Sunset Orange +XP & Multi-Task/Timer Multiplier Bar ──
                            val levelInfo = uiState.momentum.levelInfo
                            val comboToday = uiState.momentum.comboCountToday
                            val activeMultiplierLabel = when {
                                comboToday >= 4 -> "x3.0 XP"
                                comboToday == 3 -> "x2.0 XP"
                                comboToday == 2 -> "x1.5 XP"
                                else -> "x1.5 Next"
                            }
                            val comboHintText = when {
                                comboToday == 0 -> "Complete 2–3 tasks or timers for +XP Multiplier"
                                comboToday == 1 -> "1 done today • Complete 1 more for x1.5 XP!"
                                comboToday == 2 -> "x1.5 Multiplier Active • 1 more for x2.0 XP!"
                                comboToday == 3 -> "x2.0 Multiplier Active • 1 more for x3.0 XP!"
                                else -> "x3.0 Supernova Multiplier Active ($comboToday done today)"
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFFFF5EE),
                                border = BorderStroke(1.dp, WarmSunsetOrange.copy(alpha = 0.32f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { showXpElixirPreviewModal = true }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(WarmSunsetOrange.copy(alpha = 0.16f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Bolt,
                                                    contentDescription = "XP Multiplier",
                                                    tint = WarmSunsetOrange,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                                Text(
                                                    text = "Level ${levelInfo.level} ${levelInfo.rankTitle} • ${uiState.momentum.totalXp} XP",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 12.5.sp
                                                    ),
                                                    color = DeepInk,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = comboHintText,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 10.5.sp
                                                    ),
                                                    color = WarmSunsetOrange,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = WarmSunsetOrange
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Bolt,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = activeMultiplierLabel,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }

                                    // Warm Sunset Orange Level Progress Bar
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(Color(0xFFF3E2D6))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(levelInfo.levelProgress.coerceIn(0.06f, 1f))
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        colors = listOf(WarmSunsetOrange, AmberGold)
                                                    )
                                                )
                                        )
                                    }
                                }
                            }

                            // Subtle Top-3 Focus / Evening Wind-Down Bar + Shift Menu
                            val isEvening = remember { LocalTime.now().hour >= 18 }
                            val topThreeCount = uiState.momentum.topThreeTaskIds.size
                            val ritualText = when {
                                isEvening && !uiState.momentum.isEveningReviewDoneToday ->
                                    "Evening reflection • Log today's mood"
                                topThreeCount > 0 ->
                                    "Top-$topThreeCount priorities locked in for today"
                                else ->
                                    "Choose your Top-3 priorities for today"
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFF7F5F2),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            if (isEvening && !uiState.momentum.isEveningReviewDoneToday) {
                                                showEveningReviewSheet = true
                                            } else {
                                                showMorningTopThreeSheet = true
                                            }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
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
                                                tint = WarmSunsetOrange,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = ritualText,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.SemiBold,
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

                                Box {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(0xFFF7F5F2),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { showShiftMenu = true }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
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
                                                    fontWeight = FontWeight.Bold,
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
                    }
                }
            }

            // ── 3. Daily Quote of the Day Card (From the 365 Motivational Quotes PDF) ──
            item(key = "daily_quote_home_card") {
                DailyQuoteHomeCard(
                    quote = currentQuote,
                    onOpenFullQuote = { showDailyQuoteModal = true },
                    onNextQuote = { currentQuoteIndex += 1 },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // ── 4. Vertical Capsule 7-Day Date Strip (Inspired by middle screen of `image_893d531f.png`) ──
            item(key = "seven_day_capsule_strip") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    weekDays.forEach { date ->
                        val isSelected = date == uiState.selectedDate
                        val isToday = date == today
                        val dayLabel = remember(date) {
                            date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3)
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .clickable { viewModel.selectDate(date) },
                            shape = RoundedCornerShape(50),
                            color = Color.White,
                            shadowElevation = if (isSelected) 3.dp else 1.dp,
                            border = BorderStroke(
                                width = if (isSelected || isToday) 1.dp else 0.6.dp,
                                color = if (isSelected) WarmSunsetOrange else if (isToday) WarmSunsetOrange.copy(alpha = 0.5f) else Color(0xFFECEFF5)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = dayLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = if (isSelected) DeepInk else TextMutedSlate
                                )
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isSelected -> DeepInk
                                                isToday -> WarmSunsetOrange.copy(alpha = 0.14f)
                                                else -> Color(0xFFF4F5F8)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = date.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.5.sp
                                        ),
                                        color = when {
                                            isSelected -> Color.White
                                            isToday -> WarmSunsetOrange
                                            else -> DeepInk
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── 5. Subtle Care & Supplements Horizontal Strip ────────────────
            item(key = "morning_meds_strip") {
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

            // Morning Rollover Card
            if (uiState.showRolloverCard) {
                item(key = "morning_rollover_card") {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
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

            // ── 6. "Today's Tasks" Section Header + Count Badge Filter Pills (Inspired by `image_893d531f.png`) ──
            item(key = "todays_tasks_header_and_pills") {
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
                        val sectionTitle = if (uiState.selectedDate == today) {
                            "Today's Tasks"
                        } else {
                            "${uiState.selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d"))} Tasks"
                        }
                        Text(
                            text = sectionTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp
                            ),
                            color = DeepInk
                        )

                        Text(
                            text = if (selectedStreamFilter == HomeStreamFilter.ALL) "+ Add Task" else "View All",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = WarmSunsetOrange,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    if (selectedStreamFilter == HomeStreamFilter.ALL) {
                                        showAddTaskSheet = true
                                    } else {
                                        selectedStreamFilter = HomeStreamFilter.ALL
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }

                    // Horizontal Status Filter Pills with Circular Count Badges (`[4 To Do] [2 Scheduled] [3 Completed]`)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val filterSpecs = listOf(
                            Triple(HomeStreamFilter.ALL, "All", uiState.timelineEntries.size),
                            Triple(HomeStreamFilter.TODO, "To Do", pendingTasksCount),
                            Triple(HomeStreamFilter.IN_PROGRESS, "Scheduled", scheduledBlocksCount + pendingTasksCount),
                            Triple(HomeStreamFilter.DONE, "Completed", completedTasksCount)
                        )
                        filterSpecs.forEach { (filter, label, count) ->
                            val isSelected = selectedStreamFilter == filter
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) DeepInk else Color.White,
                                shadowElevation = if (isSelected) 2.dp else 1.dp,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) DeepInk else Color(0xFFECEEF3)
                                ),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { selectedStreamFilter = filter }
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 6.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) WarmSunsetOrange else Color(0xFFF2F4F7)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$count",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp
                                            ),
                                            color = if (isSelected) Color.White else DeepInk
                                        )
                                    }
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        ),
                                        color = if (isSelected) Color.White else DeepInk
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── 7. Clean White Task & Timeline Cards ─────────────────────────
            if (filteredTimelineEntries.isEmpty()) {
                item(key = "stream_empty") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        shadowElevation = 1.dp,
                        border = BorderStroke(0.8.dp, Color(0xFFECEFF5))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 28.dp, vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Your schedule is clear today. Tap + or the Voice AI mic to add a task.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp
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
                    when (entry) {
                        is TimelineEntry.TaskEntry -> {
                            SwipeToDeleteRow(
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
                onSelectMedication = { showAddMedicationSheet = true }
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

@Composable
private fun HomeProgressStatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int,
    label: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
        }
        Column {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                ),
                color = DeepInk
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = TextMutedSlate
            )
        }
    }
}
