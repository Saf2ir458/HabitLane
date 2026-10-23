package com.habitlane.app.ui.screens.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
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
import androidx.compose.ui.graphics.Color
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
import com.habitlane.app.ui.components.FixedBlockTimelineCard
import com.habitlane.app.ui.components.GoogleQuickAddSheet
import com.habitlane.app.ui.components.HabitTimelineRow
import com.habitlane.app.ui.components.MorningRolloverCard
import com.habitlane.app.ui.components.QuickAddMenuSheet
import com.habitlane.app.ui.components.RoutineItemData
import com.habitlane.app.ui.components.RoutineTimelineRow
import com.habitlane.app.ui.components.SettingsSheet
import com.habitlane.app.ui.components.SwipeToDeleteRow
import com.habitlane.app.ui.components.TaskTimelineCard
import com.habitlane.app.ui.components.TimelineEntry
import com.habitlane.app.ui.theme.CleanCyan
import com.habitlane.app.ui.theme.ElectricIndigo
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.util.SoundManager
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
    onRoutineClick: (RoutineItemData) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val extendedColors = HabitLaneTheme.extendedColors
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val soundManager = remember { SoundManager.getInstance(context) }

    val todayFormatted = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d"))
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
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showShiftMenu by remember { mutableStateOf(false) }

    var editingTask by remember { mutableStateOf<TaskItem?>(null) }
    var editingTimeBlock by remember { mutableStateOf<TimeBlock?>(null) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }

    LaunchedEffect(uiState.syncMessage) {
        uiState.syncMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSyncMessage()
        }
    }

    // Profile & Settings Bottom Sheet (Connected to Top-Right Avatar Icon)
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

    // Tap-to-Edit Task Bottom Sheet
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

    // Tap-to-Edit TimeBlock Bottom Sheet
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

    // Tap-to-Edit Habit Bottom Sheet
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = extendedColors.canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showQuickAddMenu = true },
                containerColor = ElectricIndigo,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 88.dp)
                    .shadow(elevation = 8.dp, shape = CircleShape)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Quick Add")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Clean, Uncluttered Hero Header ───────────────────────────
            item(key = "hero_header") {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Good morning, ${uiState.userName}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 22.sp,
                                    letterSpacing = (-0.5).sp
                                ),
                                color = extendedColors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = todayFormatted,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMutedSlate
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Subtle Notification Bell
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(extendedColors.surface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications",
                                    tint = TextMutedSlate,
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                            // Top-Right Profile & Settings Avatar
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(extendedColors.surface)
                                    .clickable { showSettingsSheet = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Profile & Settings",
                                    tint = ElectricIndigo,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    // Sleek Modern Flow Progress Bar (Spring Animation)
                    val animatedPercentage by animateFloatAsState(
                        targetValue = uiState.completionPercentage.toFloat(),
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "springDailyFlow"
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = extendedColors.surface,
                        border = BorderStroke(0.5.dp, extendedColors.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "DAILY FLOW",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextMutedSlate,
                                        letterSpacing = 1.sp,
                                        fontSize = 11.sp
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = ElectricIndigo.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = uiState.tasksCountText,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            color = ElectricIndigo,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "${uiState.completionPercentage}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = extendedColors.textPrimary,
                                    fontSize = 16.sp
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(extendedColors.pillBackground)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth((animatedPercentage / 100f).coerceIn(0.02f, 1f))
                                        .clip(CircleShape)
                                        .background(ElectricIndigo)
                                )
                            }

                            Text(
                                text = "${uiState.dayCapacityHoursText} • ${uiState.dayCapacityStatusText}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMutedSlate,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Clean Minimal Pill Buttons for [Sync Cal] and [+30m Shift]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !uiState.isSyncingCalendar) { requestCalendarPermission() },
                            shape = RoundedCornerShape(10.dp),
                            color = extendedColors.surface,
                            border = BorderStroke(0.5.dp, extendedColors.divider)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (uiState.isSyncingCalendar) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(12.dp),
                                        strokeWidth = 2.dp,
                                        color = ElectricIndigo
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Sync,
                                        contentDescription = "Sync Cal",
                                        tint = ElectricIndigo,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = if (uiState.isSyncingCalendar) "Syncing..." else "Sync Cal",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = extendedColors.textPrimary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Box {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showShiftMenu = true },
                                shape = RoundedCornerShape(10.dp),
                                color = extendedColors.surface,
                                border = BorderStroke(0.5.dp, extendedColors.divider)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = "Shift",
                                        tint = TextMutedSlate,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "+30m Shift ▾",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = TextMutedSlate,
                                        fontSize = 12.sp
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
                    }
                }
            }

            // ── Pinned All-Day / Multi-Hour Events Banner ([📌 All-Day: Event Title]) ──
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
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { editingTimeBlock = block },
                                shape = RoundedCornerShape(10.dp),
                                color = extendedColors.surface,
                                border = BorderStroke(0.5.dp, extendedColors.divider)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "📌",
                                        fontSize = 12.sp
                                    )
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = CleanCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "All-Day: ${block.title}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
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

            // Morning Rollover Card (Anti-churn Fresh Start protocol)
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

            // Stream Header
            item(key = "stream_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TODAY'S FLOW",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextMutedSlate,
                        letterSpacing = 1.2.sp,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "${uiState.timelineEntries.size} items",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMutedSlate,
                        fontSize = 11.sp
                    )
                }
            }

            // ── Calm Minimalist Empty State or Unified Chronological Stream ──
            if (uiState.timelineEntries.isEmpty()) {
                item(key = "stream_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 56.dp),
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
            } else {
                items(
                    items = uiState.timelineEntries,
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

        // Quick Add Menu Bottom Sheet
        if (showQuickAddMenu) {
            QuickAddMenuSheet(
                onDismiss = { showQuickAddMenu = false },
                onSelectTask = { showAddTaskSheet = true },
                onSelectTimeBlock = { showCreateTimeBlockSheet = true },
                onSelectRoutine = { showCreateRoutineSheet = true }
            )
        }

        // Create Time Block Bottom Sheet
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

        // Create Routine Bottom Sheet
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

        // Quick Add Task Modal Bottom Sheet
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
