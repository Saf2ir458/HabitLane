package com.habitlane.app.ui.screens.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.data.local.entity.Habit
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TimeBlock
import com.habitlane.app.service.calendar.rememberCalendarPermissionLauncher
import com.habitlane.app.ui.components.CreateRoutineSheet
import com.habitlane.app.ui.components.CreateTimeBlockSheet
import com.habitlane.app.ui.components.EditHabitSheet
import com.habitlane.app.ui.components.EditTaskSheet
import com.habitlane.app.ui.components.EditTimeBlockSheet
import com.habitlane.app.ui.components.EveningReviewSheet
import com.habitlane.app.ui.components.FixedBlockTimelineCard
import com.habitlane.app.ui.components.GoogleQuickAddSheet
import com.habitlane.app.ui.components.HabitLaneLogoBadge
import com.habitlane.app.ui.components.HabitTimelineRow
import com.habitlane.app.ui.components.MomentumRitualBanner
import com.habitlane.app.ui.components.MorningRolloverCard
import com.habitlane.app.ui.components.MorningTopThreeSheet
import com.habitlane.app.ui.components.QuickAddMenuSheet
import com.habitlane.app.ui.components.RoutineItemData
import com.habitlane.app.ui.components.RoutineTimelineRow
import com.habitlane.app.ui.components.SettingsSheet
import com.habitlane.app.ui.components.SwipeToDeleteRow
import com.habitlane.app.ui.components.TaskTimelineCard
import com.habitlane.app.ui.components.TimelineEntry
import com.habitlane.app.ui.screens.care.AddMedicationSheet
import com.habitlane.app.ui.screens.care.MorningMedsStrip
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

private enum class HomeStreamFilter(val label: String) {
    ALL("All"),
    TODO("To Do"),
    DONE("Completed")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
    onRoutineClick: (RoutineItemData) -> Unit = {},
    onNavigateToInsights: () -> Unit = {}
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
        (0..5).map { startOfWeek.plusDays(it.toLong()) }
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
    var selectedStreamFilter by remember { mutableStateOf(HomeStreamFilter.ALL) }

    var editingTask by remember { mutableStateOf<TaskItem?>(null) }
    var editingTimeBlock by remember { mutableStateOf<TimeBlock?>(null) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }

    LaunchedEffect(uiState.syncMessage) {
        uiState.syncMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSyncMessage()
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
    val pendingTasksCount = totalTasksCount - completedTasksCount

    val filteredTimelineEntries = remember(uiState.timelineEntries, selectedStreamFilter) {
        when (selectedStreamFilter) {
            HomeStreamFilter.ALL -> uiState.timelineEntries
            HomeStreamFilter.TODO -> uiState.timelineEntries.filter { entry ->
                when (entry) {
                    is TimelineEntry.TaskEntry -> !entry.task.isCompleted
                    is TimelineEntry.HabitEntry -> !entry.isCompleted
                    is TimelineEntry.RoutineEntry -> entry.routine.completedSteps < entry.routine.totalSteps || entry.routine.totalSteps == 0
                    is TimelineEntry.BlockEntry -> true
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
        containerColor = extendedColors.canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showQuickAddMenu = true },
                containerColor = WarmSunsetOrange,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 88.dp)
                    .shadow(elevation = 10.dp, shape = CircleShape)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Quick Add")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 18.dp, bottom = 130.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Clean Editorial Header (Inspired by Things 3, Apple Fitness & Reference Images) ──
            item(key = "hero_header") {
                val formattedDate = remember(today) {
                    today.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault()))
                }
                val greetingPrefix = remember {
                    val hour = LocalTime.now().hour
                    when {
                        hour < 12 -> "Good morning"
                        hour < 17 -> "Good afternoon"
                        else -> "Good evening"
                    }
                }
                val animatedProgress by animateFloatAsState(
                    targetValue = (uiState.completionPercentage / 100f).coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
                    label = "dailyMomentumProgress"
                )

                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Top Bar: Pure Orange Squircle Logo + Formatted Date + Subtle Streak/Add/Profile
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            HabitLaneLogoBadge(
                                size = 42.dp,
                                cornerRadius = 13.dp,
                                modifier = Modifier.clickable { onNavigateToInsights() }
                            )

                            Column {
                                Text(
                                    text = formattedDate,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = TextMutedSlate
                                )
                                Text(
                                    text = "$greetingPrefix, ${uiState.userName.ifBlank { "Friend" }}",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 21.sp,
                                        letterSpacing = (-0.5).sp
                                    ),
                                    color = extendedColors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Subtle Streak Pill (Taps through to Insights)
                            Surface(
                                shape = CircleShape,
                                color = extendedColors.surface,
                                border = BorderStroke(0.8.dp, extendedColors.divider),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onNavigateToInsights() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = "Streak",
                                        tint = WarmSunsetOrange,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${uiState.momentum.streakDays}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = extendedColors.textPrimary,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            // Subtle Profile/Settings Avatar Button
                            Surface(
                                shape = CircleShape,
                                color = extendedColors.surface,
                                border = BorderStroke(0.8.dp, extendedColors.divider),
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable { showSettingsSheet = true }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Profile & Settings",
                                        tint = extendedColors.textPrimary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 2. Sleek Daily Momentum Bar: Single thin, elegant progress line beneath the greeting
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = extendedColors.surface,
                        border = BorderStroke(0.8.dp, extendedColors.divider),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onNavigateToInsights() }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val activeHoursLabel = uiState.dayCapacityHoursText.replace("planned", "scheduled")
                                Text(
                                    text = "${uiState.completionPercentage}% • $activeHoursLabel",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    ),
                                    color = extendedColors.textPrimary
                                )

                                Text(
                                    text = "$completedTasksCount of $totalTasksCount done",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    ),
                                    color = TextMutedSlate
                                )
                            }

                            // Thin 6.dp Sleek Progress Line
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(extendedColors.pillBackground)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedProgress.coerceAtLeast(if (uiState.completionPercentage > 0) 0.04f else 0f))
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(WarmSunsetOrange)
                                )
                            }

                            // Quiet Editorial Daily Focus / Reflection Row (Ref image_7a9607c3.png)
                            val isEvening = remember { LocalTime.now().hour >= 18 }
                            val topThreeCount = uiState.momentum.topThreeTaskIds.size
                            val ritualText = when {
                                isEvening && !uiState.momentum.isEveningReviewDoneToday ->
                                    "Evening reflection • Log today's mood & wind down"
                                topThreeCount > 0 ->
                                    "Top-$topThreeCount priorities locked in for today"
                                else ->
                                    "Choose your Top-3 priorities for today"
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = extendedColors.pillBackground,
                                modifier = Modifier
                                    .fillMaxWidth()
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
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp
                                            ),
                                            color = extendedColors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = TextMutedSlate,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 3. Minimal Action Row: Clean Ghost Pills [↻ Sync Cal] and [+30m Shift]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(enabled = !uiState.isSyncingCalendar) { requestCalendarPermission() },
                            shape = RoundedCornerShape(50),
                            color = extendedColors.surface,
                            border = BorderStroke(0.8.dp, extendedColors.divider)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (uiState.isSyncingCalendar) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(12.dp),
                                        strokeWidth = 2.dp,
                                        color = WarmSunsetOrange
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Sync,
                                        contentDescription = "Sync Cal",
                                        tint = WarmSunsetOrange,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                                Text(
                                    text = if (uiState.isSyncingCalendar) "Syncing..." else "Sync Cal",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = extendedColors.textPrimary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Box {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showShiftMenu = true },
                                shape = RoundedCornerShape(50),
                                color = extendedColors.surface,
                                border = BorderStroke(0.8.dp, extendedColors.divider)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = "Shift",
                                        tint = TextMutedSlate,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "+30m Shift ▾",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextMutedSlate,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showShiftMenu,
                                onDismissRequest = { showShiftMenu = false },
                                modifier = Modifier.background(extendedColors.surface)
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "+30 Minutes",
                                            fontWeight = FontWeight.Medium,
                                            color = extendedColors.textPrimary,
                                            fontSize = 13.sp
                                        )
                                    },
                                    onClick = {
                                        showShiftMenu = false
                                        if (uiState.soundAndHapticsEnabled) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                        viewModel.shiftDay(30)
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "+1 Hour",
                                            fontWeight = FontWeight.Medium,
                                            color = extendedColors.textPrimary,
                                            fontSize = 13.sp
                                        )
                                    },
                                    onClick = {
                                        showShiftMenu = false
                                        if (uiState.soundAndHapticsEnabled) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                        viewModel.shiftDay(60)
                                    }
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showEveningReviewSheet = true },
                            shape = RoundedCornerShape(50),
                            color = extendedColors.surface,
                            border = BorderStroke(0.8.dp, extendedColors.divider)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NightlightRound,
                                    contentDescription = "Wind Down",
                                    tint = TextMutedSlate,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Wind Down",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextMutedSlate,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // 4. Clean 6-Day Capsule Week Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        weekDays.forEach { date ->
                            val isToday = date == today
                            val dayLabel = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3)
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(50),
                                color = extendedColors.surface,
                                border = BorderStroke(
                                    width = if (isToday) 1.2.dp else 0.8.dp,
                                    color = if (isToday) WarmSunsetOrange else extendedColors.divider
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 9.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = dayLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isToday) WarmSunsetOrange else TextMutedSlate,
                                        fontSize = 11.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(if (isToday) WarmSunsetOrange else extendedColors.pillBackground),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = date.dayOfMonth.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isToday) Color.White else extendedColors.textPrimary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── Subtle "Morning Meds" & Supplements Horizontal Strip ─────────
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

            // ── Pinned All-Day / Multi-Hour Events Banner ────────────────────
            if (uiState.pinnedAllDayBlocks.isNotEmpty()) {
                item(key = "pinned_all_day_chips") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        uiState.pinnedAllDayBlocks.forEach { block ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { editingTimeBlock = block },
                                shape = RoundedCornerShape(16.dp),
                                color = extendedColors.surface,
                                border = BorderStroke(0.8.dp, extendedColors.divider)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(text = "📌", fontSize = 13.sp)
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = RoyalBlueAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "All-Day: ${block.title}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = extendedColors.textPrimary,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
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

            // ── "Today's Tasks" Section Header + Status Filter Pills (Reference Image 2) ──
            item(key = "stream_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's Tasks",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp
                            ),
                            color = extendedColors.textPrimary
                        )
                        Text(
                            text = "${uiState.timelineEntries.size} items",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = TextMutedSlate,
                            fontSize = 12.sp
                        )
                    }

                    // Filter Pills with Count Circles (Reference Image 2: [4 To Do] [2 Completed])
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val filterItems = listOf(
                            Triple(HomeStreamFilter.ALL, "All", uiState.timelineEntries.size),
                            Triple(HomeStreamFilter.TODO, "To Do", pendingTasksCount),
                            Triple(HomeStreamFilter.DONE, "Completed", completedTasksCount)
                        )
                        filterItems.forEach { (filter, label, count) ->
                            val isSelected = selectedStreamFilter == filter
                            Surface(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { selectedStreamFilter = filter },
                                shape = CircleShape,
                                color = if (isSelected) WarmSunsetOrange else extendedColors.surface,
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isSelected) WarmSunsetOrange else extendedColors.divider
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) Color.White else extendedColors.pillBackground
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$count",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isSelected) WarmSunsetOrange else extendedColors.textPrimary,
                                            fontSize = 10.sp
                                        )
                                    }
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else extendedColors.textPrimary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── Calm Minimalist Empty State or Unified Chronological Stream ──
            if (filteredTimelineEntries.isEmpty()) {
                item(key = "stream_empty") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = extendedColors.surface,
                        border = BorderStroke(0.8.dp, extendedColors.divider)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 28.dp, vertical = 44.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Your lane is clear today. Tap + to add a task, time block, or sync your calendar.",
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
                                    onClick = { editingTask = entry.task }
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
private fun ProgressBreakdownRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int,
    label: String,
    iconTint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
        }
        Column {
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                ),
                color = Color.White
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.65f)
                )
            )
        }
    }
}
