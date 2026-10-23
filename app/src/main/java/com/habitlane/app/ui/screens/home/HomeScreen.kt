package com.habitlane.app.ui.screens.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TimeBlock
import com.habitlane.app.service.calendar.rememberCalendarPermissionLauncher
import com.habitlane.app.ui.components.CreateRoutineSheet
import com.habitlane.app.ui.components.CreateTimeBlockSheet
import com.habitlane.app.ui.components.FixedBlockTimelineCard
import com.habitlane.app.ui.components.GoogleQuickAddSheet
import com.habitlane.app.ui.components.HabitTimelineRow
import com.habitlane.app.ui.components.QuickAddMenuSheet
import com.habitlane.app.ui.components.RoutineItemData
import com.habitlane.app.ui.components.RoutineTimelineRow
import com.habitlane.app.ui.components.TaskTimelineCard
import com.habitlane.app.ui.components.TimelineEntry
import com.habitlane.app.ui.theme.HabitLaneTheme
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
    var selectedTimeBlockForDetails by remember { mutableStateOf<TimeBlock?>(null) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showShiftMenu by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.syncMessage) {
        uiState.syncMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSyncMessage()
        }
    }

    // Profile & Settings Dialog
    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            containerColor = Color(0xFF13151B),
            shape = RoundedCornerShape(20.dp),
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Account & Preferences",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF8FAFC)
                    )
                    IconButton(
                        onClick = { showProfileDialog = false },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // User Badge
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1A1D24),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4F46E5).copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = uiState.userName.take(1).uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = Color(0xFF818CF8)
                                )
                            }
                            Column {
                                Text(
                                    text = uiState.userName,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFF8FAFC),
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "HabitLane Pro • Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                        }
                    }

                    // Preferences
                    Text(
                        text = "Preferences",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF64748B),
                        letterSpacing = 1.sp
                    )

                    var notificationsEnabled by remember { mutableStateOf(true) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Routine Reminders",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFF8FAFC)
                        )
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = { notificationsEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFFF8FAFC),
                                checkedTrackColor = Color(0xFF4F46E5),
                                uncheckedThumbColor = Color(0xFF94A3B8),
                                uncheckedTrackColor = Color(0xFF1A1D24)
                            )
                        )
                    }

                    // Database Seeding
                    Text(
                        text = "Data Management",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF64748B),
                        letterSpacing = 1.sp
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                viewModel.seedDefaultData()
                                showProfileDialog = false
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF1A1D24)
                    ) {
                        Text(
                            text = "Load Fresh Starter Routines & Tasks",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF818CF8),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showProfileDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Done", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF090A0F),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showQuickAddMenu = true },
                containerColor = Color(0xFF4F46E5),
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
                    // Top Row: Greeting, Date, and Subtle Notification Bell / Profile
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
                                    letterSpacing = (-0.4).sp
                                ),
                                color = Color(0xFFF8FAFC)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = todayFormatted,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8)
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
                                    .background(Color(0xFF13151B)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications",
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                            // Profile Avatar
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF13151B))
                                    .clickable { showProfileDialog = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Profile",
                                    tint = Color(0xFF4F46E5),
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
                        color = Color(0xFF13151B),
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.05f)),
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
                                        color = Color(0xFF94A3B8),
                                        letterSpacing = 1.sp,
                                        fontSize = 11.sp
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFF4F46E5).copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = uiState.tasksCountText,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF818CF8),
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "${uiState.completionPercentage}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF8FAFC),
                                    fontSize = 16.sp
                                )
                            }

                            // 5dp Minimal Modern Progress Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1A1D24))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth((animatedPercentage / 100f).coerceIn(0.02f, 1f))
                                        .clip(CircleShape)
                                        .background(Color(0xFF4F46E5))
                                )
                            }

                            // Subdued Metadata & Capacity Info
                            Text(
                                text = "${uiState.dayCapacityHoursText} • ${uiState.dayCapacityStatusText}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF64748B),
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
                        // Sync Cal Pill
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !uiState.isSyncingCalendar) { requestCalendarPermission() },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF13151B),
                            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.05f))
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
                                        color = Color(0xFF4F46E5)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Sync,
                                        contentDescription = "Sync Cal",
                                        tint = Color(0xFF4F46E5),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = if (uiState.isSyncingCalendar) "Syncing..." else "Sync Cal",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFF8FAFC),
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Shift Day Dropdown Pill
                        Box {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showShiftMenu = true },
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF13151B),
                                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.05f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = "Shift",
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "+30m Shift ▾",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF94A3B8),
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showShiftMenu,
                                onDismissRequest = { showShiftMenu = false },
                                modifier = Modifier.background(Color(0xFF13151B))
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "+30 Minutes",
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFFF8FAFC),
                                            fontSize = 13.sp
                                        )
                                    },
                                    onClick = {
                                        showShiftMenu = false
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.shiftDay(30)
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "+1 Hour",
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFFF8FAFC),
                                            fontSize = 13.sp
                                        )
                                    },
                                    onClick = {
                                        showShiftMenu = false
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.shiftDay(60)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // ── Pinned All-Day Events (Single-line Compact Pill) ───────────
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
                                    .clickable { selectedTimeBlockForDetails = block },
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF13151B),
                                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.05f))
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
                                        tint = Color(0xFF38BDF8),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "All-Day: ${block.title}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFFF8FAFC),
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
                        com.habitlane.app.ui.components.MorningRolloverCard(
                            itemCount = uiState.yesterdayUnfinishedTasks.size,
                            onRollIntoToday = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.rollYesterdayTasksIntoToday()
                            },
                            onMoveToBacklog = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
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
                        color = Color(0xFF64748B),
                        letterSpacing = 1.2.sp,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "${uiState.timelineEntries.size} items",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF64748B),
                        fontSize = 11.sp
                    )
                }
            }

            // ── Unified Chronological Day Stream (Borderless List Architecture) ──
            if (uiState.timelineEntries.isEmpty()) {
                item(key = "stream_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No tasks or events scheduled today.\nTap + below to add a task or time block!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF64748B),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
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
                            TaskTimelineCard(
                                task = entry.task,
                                onToggle = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    soundManager.playCheckClick()
                                    viewModel.toggleTask(entry.task)
                                }
                            )
                        }
                        is TimelineEntry.BlockEntry -> {
                            FixedBlockTimelineCard(
                                timeBlock = entry.timeBlock,
                                onClick = { selectedTimeBlockForDetails = entry.timeBlock }
                            )
                        }
                        is TimelineEntry.RoutineEntry -> {
                            RoutineTimelineRow(
                                routine = entry.routine,
                                scheduledTimestamp = entry.scheduledTimestamp,
                                onClick = { onRoutineClick(entry.routine) }
                            )
                        }
                        is TimelineEntry.HabitEntry -> {
                            HabitTimelineRow(
                                habit = entry.habit,
                                isCompleted = entry.isCompleted,
                                onToggle = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    soundManager.playCheckClick()
                                    viewModel.toggleHabit(entry.habit)
                                }
                            )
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

        // Time Block Detail / Delete Dialog
        if (selectedTimeBlockForDetails != null) {
            val block = selectedTimeBlockForDetails!!
            AlertDialog(
                onDismissRequest = { selectedTimeBlockForDetails = null },
                containerColor = Color(0xFF13151B),
                shape = RoundedCornerShape(20.dp),
                title = {
                    Text(
                        text = block.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF8FAFC)
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Category: ${block.category}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF818CF8)
                        )
                        Text(
                            text = if (block.isLocalOnly) {
                                "Would you like to delete this personal time block from your schedule?"
                            } else {
                                "This is a synced external Google Calendar event."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                },
                confirmButton = {
                    if (block.isLocalOnly) {
                        Button(
                            onClick = {
                                viewModel.deleteTimeBlockById(block.id)
                                selectedTimeBlockForDetails = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Delete Block", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Button(
                            onClick = { selectedTimeBlockForDetails = null },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Close", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
                dismissButton = {
                    if (block.isLocalOnly) {
                        TextButton(onClick = { selectedTimeBlockForDetails = null }) {
                            Text("Cancel", color = Color(0xFF94A3B8))
                        }
                    }
                }
            )
        }

        // Google-Grade Quick Add Task Modal Bottom Sheet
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
