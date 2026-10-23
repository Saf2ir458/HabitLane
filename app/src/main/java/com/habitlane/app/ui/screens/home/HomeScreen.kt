package com.habitlane.app.ui.screens.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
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
import com.habitlane.app.ui.components.GoogleQuickAddSheet
import com.habitlane.app.ui.components.HabitLaneLogoBadge
import com.habitlane.app.ui.components.MorningRolloverCard
import com.habitlane.app.ui.components.MorningTopThreeSheet
import com.habitlane.app.ui.components.QuickAddMenuSheet
import com.habitlane.app.ui.components.RoutineItemData
import com.habitlane.app.ui.components.SettingsSheet
import com.habitlane.app.ui.components.ShakuroConcentricChart
import com.habitlane.app.ui.components.TimelineEntry
import com.habitlane.app.ui.screens.care.AddMedicationSheet
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.ShakuroBadgeRedBg
import com.habitlane.app.ui.theme.ShakuroBadgeRedText
import com.habitlane.app.ui.theme.ShakuroBadgeTealBg
import com.habitlane.app.ui.theme.ShakuroBadgeTealText
import com.habitlane.app.ui.theme.ShakuroBlue
import com.habitlane.app.ui.theme.ShakuroOrange
import com.habitlane.app.ui.theme.ShakuroTeal
import com.habitlane.app.ui.theme.ShakuroTextDark
import com.habitlane.app.ui.theme.ShakuroTextMuted
import com.habitlane.app.ui.theme.WarmSunsetOrange
import com.habitlane.app.ui.util.SoundManager
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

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
    val weekDays = remember(uiState.selectedDate) {
        val startOfWeek = uiState.selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        (0..6).map { startOfWeek.plusDays(it.toLong()) }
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
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var newGroupName by remember { mutableStateOf("") }
    var newGroupColor by remember { mutableStateOf("#2B60E6") }

    var editingTask by remember { mutableStateOf<TaskItem?>(null) }
    var editingTimeBlock by remember { mutableStateOf<TimeBlock?>(null) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }

    // Tag chips state
    var selectedTag by remember { mutableStateOf<String?>("Design") }

    LaunchedEffect(uiState.syncMessage) {
        uiState.syncMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSyncMessage()
        }
    }

    // Create New Group Dialog
    if (showCreateGroupDialog) {
        val colors = listOf("#2B60E6", "#FF6433", "#14B8A6", "#8B5CF6", "#F59E0B", "#10B981")
        AlertDialog(
            onDismissRequest = { showCreateGroupDialog = false },
            title = {
                Text(
                    text = "Create New Group",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ShakuroTextDark)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newGroupName,
                        onValueChange = { newGroupName = it },
                        label = { Text("Group Name (e.g. Work, Study, Project)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Select Accent Color", style = MaterialTheme.typography.labelSmall, color = ShakuroTextMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        colors.forEach { hex ->
                            val isSelected = newGroupColor == hex
                            val color = Color(android.graphics.Color.parseColor(hex))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) ShakuroTextDark else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { newGroupColor = hex }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newGroupName.isNotBlank()) {
                            viewModel.createGroup(newGroupName.trim(), newGroupColor)
                            newGroupName = ""
                            showCreateGroupDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ShakuroBlue)
                ) {
                    Text("Create", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateGroupDialog = false }) {
                    Text("Cancel", color = ShakuroTextMuted)
                }
            }
        )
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = extendedColors.canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddTaskSheet = true },
                containerColor = ShakuroBlue,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 88.dp)
                    .shadow(elevation = 8.dp, shape = CircleShape)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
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
            // ── TOP BAR: Avatar, Title & Quick Sync ──────────────────────────
            item(key = "top_bar") {
                val formattedSelectedDate = remember(uiState.selectedDate) {
                    uiState.selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault()))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HabitLaneLogoBadge(
                            size = 40.dp,
                            cornerRadius = 12.dp,
                            modifier = Modifier.clickable { onNavigateToInsights() }
                        )
                        Column {
                            Text(
                                text = formattedSelectedDate,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = ShakuroTextMuted
                                )
                            )
                            Text(
                                text = "Hello, ${uiState.userName.ifBlank { "Friend" }}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = ShakuroTextDark
                                )
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Quick Sync All Events Pill
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.dp, extendedColors.divider),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(enabled = !uiState.isSyncingCalendar) {
                                    requestCalendarPermission()
                                }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (uiState.isSyncingCalendar) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = ShakuroBlue)
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Sync, contentDescription = "Sync", tint = ShakuroBlue, modifier = Modifier.size(14.dp))
                                        Text("Sync All", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ShakuroBlue, fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        // Settings Avatar Button
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.dp, extendedColors.divider),
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable { showSettingsSheet = true }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, contentDescription = "Settings", tint = ShakuroTextDark, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // ── SECTION 1: TOP CATEGORY / GROUP CARDS (from photo) ───────────
            item(key = "groups_row") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Dynamically render task groups matching photo ("General", "Meetings", "Trip", etc.)
                        val groups = if (uiState.taskGroups.isNotEmpty()) uiState.taskGroups else listOf(
                            com.habitlane.app.ui.screens.home.TaskGroupUiModel(1, "General", 16, "#2B60E6"),
                            com.habitlane.app.ui.screens.home.TaskGroupUiModel(2, "Meetings", 8, "#FF6433"),
                            com.habitlane.app.ui.screens.home.TaskGroupUiModel(3, "Trip", 4, "#14B8A6")
                        )

                        items(groups) { group ->
                            val accentColor = try {
                                Color(android.graphics.Color.parseColor(group.colorHex))
                            } catch (_: Exception) {
                                ShakuroBlue
                            }
                            ShakuroGroupCard(
                                title = group.name,
                                countText = "${group.count} tasks",
                                accentColor = accentColor,
                                onEdit = { showCreateGroupDialog = true }
                            )
                        }
                    }

                    // "+ CREATE NEW GROUP" Royal Blue Button
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Button(
                            onClick = { showCreateGroupDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ShakuroBlue,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "CREATE NEW GROUP",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        letterSpacing = 0.5.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // ── SECTION 2: DATE QUICK PILLS & TAG CHIPS (from photo) ─────────
            item(key = "date_and_tags_row") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Date Pills ("⭐ Today", "📅 Tomorrow") & Action Icons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val isToday = uiState.selectedDate == today
                        val isTomorrow = uiState.selectedDate == today.plusDays(1)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // "⭐ Today" Pill
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isToday) ShakuroBadgeRedBg else Color.White,
                                border = BorderStroke(1.dp, if (isToday) ShakuroOrange else extendedColors.divider),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.selectToday() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (isToday) ShakuroOrange else ShakuroTextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Today",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = if (isToday) ShakuroOrange else ShakuroTextDark
                                        )
                                    )
                                }
                            }

                            // "📅 Tomorrow" Pill
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isTomorrow) Color(0xFFEFF6FF) else Color.White,
                                border = BorderStroke(1.dp, if (isTomorrow) ShakuroBlue else extendedColors.divider),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.selectTomorrow() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = if (isTomorrow) ShakuroBlue else ShakuroTextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Tomorrow",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = if (isTomorrow) ShakuroBlue else ShakuroTextDark
                                        )
                                    )
                                }
                            }
                        }

                        // Squircle quick action icons from photo
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            QuickIconPill(icon = Icons.Default.CalendarMonth, onClick = { viewModel.nextDay() })
                            QuickIconPill(icon = Icons.Default.Notifications, onClick = {})
                            QuickIconPill(icon = Icons.Default.Tag, onClick = { showCreateGroupDialog = true })
                        }
                    }

                    // Tag chips row: [Design] [Home] [+ Add tag]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ShakuroBlue,
                            modifier = Modifier.clickable { selectedTag = "Design" }
                        ) {
                            Text(
                                text = "Design",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.White),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = ShakuroTeal,
                            modifier = Modifier.clickable { selectedTag = "Home" }
                        ) {
                            Text(
                                text = "Home",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.White),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.dp, extendedColors.divider),
                            modifier = Modifier.clickable { showCreateGroupDialog = true }
                        ) {
                            Text(
                                text = "+ Add tag",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium, color = ShakuroTextMuted),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // ── SECTION 3: TOP-RIGHT DAY SELECTOR STRIP (from photo) ─────────
            item(key = "day_selector_strip") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, extendedColors.divider),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        weekDays.forEach { date ->
                            val isSelected = date == uiState.selectedDate
                            val dayNumber = date.dayOfMonth.toString()
                            val dayName = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3)

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) ShakuroBlue else Color.Transparent,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { viewModel.selectDate(date) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = dayNumber,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            color = if (isSelected) Color.White else ShakuroTextDark
                                        )
                                    )
                                    Text(
                                        text = dayName,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.sp,
                                            color = if (isSelected) Color.White.copy(alpha = 0.9f) else ShakuroTextMuted
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── SECTION 4: STATUS CARDS & CONCENTRIC PROGRESS DONUT ──────────
            item(key = "status_cards_and_chart") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Two side-by-side status cards matching top middle of photo:
                    // 1) MEETINGS -> "Amanda at Ruth's" [TODAY badge]
                    // 2) TRIP -> "Holidays in Norway" [SAT badge]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ShakuroStatusMiniCard(
                            category = "MEETINGS",
                            title = "Amanda at Ruth's",
                            badgeText = "TODAY",
                            badgeBg = ShakuroBadgeRedBg,
                            badgeTextColor = ShakuroBadgeRedText,
                            iconColor = ShakuroOrange,
                            modifier = Modifier.weight(1f)
                        )

                        ShakuroStatusMiniCard(
                            category = "TRIP",
                            title = "Holidays in Norway",
                            badgeText = "SAT",
                            badgeBg = ShakuroBadgeTealBg,
                            badgeTextColor = ShakuroBadgeTealText,
                            iconColor = ShakuroTeal,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Concentric Circular Donut Chart matching photo:
                    // Outer Ring: Blue (All Tasks 70%)
                    // Middle Ring: Orange (Meetings / Shakuro 40%)
                    // Inner Ring: Teal (Trip / Documo 80%)
                    ShakuroConcentricChart(
                        outerProgress = uiState.outerProgress,
                        middleProgress = uiState.middleProgress,
                        innerProgress = uiState.innerProgress,
                        outerLabel = uiState.outerLabel,
                        middleLabel = uiState.middleLabel,
                        innerLabel = uiState.innerLabel
                    )
                }
            }

            // ── SECTION 5: TASK CHECKLIST CARD (Faithful to photo) ───────────
            item(key = "tasks_checklist_card") {
                val selectedDayTasks = uiState.todayTasks
                val formattedHeader = when (uiState.selectedDate) {
                    today -> "Tasks for Today"
                    today.plusDays(1) -> "Tasks for Tomorrow"
                    else -> "Tasks for " + uiState.selectedDate.format(DateTimeFormatter.ofPattern("MMM d"))
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, extendedColors.divider),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formattedHeader,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = ShakuroTextDark
                                )
                            )

                            Text(
                                text = "${selectedDayTasks.count { it.isCompleted }}/${selectedDayTasks.size}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = ShakuroTextMuted
                                )
                            )
                        }

                        if (selectedDayTasks.isEmpty()) {
                            // Friendly empty state allowing 1-tap adding
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "No tasks yet for this day",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ShakuroTextMuted
                                )
                                TextButton(onClick = { showAddTaskSheet = true }) {
                                    Text("+ Add task for this day", color = ShakuroBlue, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            selectedDayTasks.forEach { task ->
                                ShakuroChecklistRow(
                                    task = task,
                                    onToggle = {
                                        if (uiState.soundAndHapticsEnabled) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            soundManager.playCompleteChime()
                                        }
                                        viewModel.toggleTask(task)
                                    },
                                    onClick = { editingTask = task }
                                )
                            }
                        }

                        // "+ Add subtask / task" button at bottom of card
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showAddTaskSheet = true }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = ShakuroTextMuted, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Add subtask / task",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = ShakuroTextMuted
                                )
                            )
                        }
                    }
                }
            }

            // ── SECTION 6: HOURLY TIMELINE WITH LIVE TIME MARKER ─────────────
            item(key = "hourly_timeline") {
                val isToday = uiState.selectedDate == today
                val nowTime = remember { LocalTime.now() }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, extendedColors.divider),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp, horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Daily Schedule",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = ShakuroTextDark
                                )
                            )

                            TextButton(onClick = { showCreateTimeBlockSheet = true }) {
                                Text("+ Time Block", color = ShakuroBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        // Hours timeline: 9 am, 10 am, 11 am, 12 pm, 1 pm, 2 pm, 3 pm, 4 pm, 5 pm
                        val hours = listOf(9, 10, 11, 12, 13, 14, 15, 16, 17)
                        val zoneId = remember { ZoneId.systemDefault() }

                        hours.forEach { hour ->
                            val label = when {
                                hour == 12 -> "12 pm"
                                hour > 12 -> "${hour - 12} pm"
                                else -> "$hour am"
                            }
                            val isCurrentHour = isToday && nowTime.hour == hour

                            // Check if any timeline entries fall in this hour
                            val entriesInHour = uiState.timelineEntries.filter { entry ->
                                val dt = Instant.ofEpochMilli(entry.timestamp).atZone(zoneId).toLocalDateTime()
                                dt.hour == hour
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isCurrentHour) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = if (isCurrentHour) ShakuroBlue else ShakuroTextMuted
                                        ),
                                        modifier = Modifier.width(50.dp)
                                    )

                                    if (isCurrentHour) {
                                        // Live current-time blue line with dot marker ●──────
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(ShakuroBlue)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(2.dp)
                                                    .background(ShakuroBlue)
                                            )
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(0.8.dp)
                                                .background(extendedColors.divider)
                                        )
                                    }
                                }

                                // If events exist at this hour, render event cards
                                entriesInHour.forEach { entry ->
                                    when (entry) {
                                        is TimelineEntry.BlockEntry -> {
                                            val b = entry.timeBlock
                                            val startStr = Instant.ofEpochMilli(b.startTimestamp).atZone(zoneId).format(DateTimeFormatter.ofPattern("hh:mm a"))
                                            val endStr = Instant.ofEpochMilli(b.endTimestamp).atZone(zoneId).format(DateTimeFormatter.ofPattern("hh:mm a"))
                                            val accent = try {
                                                Color(android.graphics.Color.parseColor(b.colorHex))
                                            } catch (_: Exception) {
                                                if (b.isLocalOnly) ShakuroOrange else ShakuroTeal
                                            }
                                            ShakuroTimelineEventCard(
                                                category = if (!b.isLocalOnly) "GOOGLE CAL" else b.category.uppercase(),
                                                title = b.title,
                                                timeRange = "$startStr - $endStr",
                                                accentColor = accent,
                                                onClick = { editingTimeBlock = b }
                                            )
                                        }
                                        is TimelineEntry.TaskEntry -> {
                                            val t = entry.task
                                            val timeStr = t.scheduledTime?.let {
                                                Instant.ofEpochMilli(it).atZone(zoneId).format(DateTimeFormatter.ofPattern("hh:mm a"))
                                            } ?: "Anytime"
                                            ShakuroTimelineEventCard(
                                                category = "TASK",
                                                title = t.title,
                                                timeRange = "$timeStr (${t.durationMinutes}m)",
                                                accentColor = ShakuroBlue,
                                                onClick = { editingTask = t }
                                            )
                                        }
                                        else -> {}
                                    }
                                }

                                // Quick slot to add a block at this hour if empty
                                if (entriesInHour.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 50.dp)
                                            .height(24.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable {
                                                viewModel.quickAddTask(
                                                    title = "New task",
                                                    durationMinutes = 30,
                                                    date = uiState.selectedDate,
                                                    hour = hour,
                                                    minute = 0
                                                )
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── SECTION 7: BOTTOM REMINDER PILL CARD (from photo) ────────────
            item(key = "bottom_reminder") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, extendedColors.divider),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ShakuroBadgeRedBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.PieChart, contentDescription = null, tint = ShakuroOrange, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text(
                                    text = "Amanda at Ruth's",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = ShakuroTextDark
                                    )
                                )
                                Text(
                                    text = "TODAY, 4 P.M.",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = ShakuroBadgeRedText,
                                        letterSpacing = 0.5.sp
                                    )
                                )
                            }
                        }

                        Icon(Icons.Default.Schedule, contentDescription = null, tint = ShakuroTextMuted, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Quick Add Task Sheet
        if (showAddTaskSheet) {
            GoogleQuickAddSheet(
                onDismiss = { showAddTaskSheet = false },
                initialDate = uiState.selectedDate,
                onSaveTaskWithDateTime = { title, duration, priority, date, hour, min ->
                    viewModel.quickAddTask(
                        title = title,
                        durationMinutes = duration,
                        priority = priority,
                        date = date,
                        hour = hour,
                        minute = min
                    )
                }
            )
        }

        // Create Time Block Sheet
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
                        category = category,
                        date = uiState.selectedDate
                    )
                    showCreateTimeBlockSheet = false
                }
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// COMPONENT HELPERS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ShakuroGroupCard(
    title: String,
    countText: String,
    accentColor: Color,
    onEdit: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE5E9F2)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .width(160.dp)
            .height(84.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Vertical colored indicator bar
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(accentColor)
                )

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = ShakuroTextDark
                        )
                    )
                    Text(
                        text = countText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = ShakuroTextMuted
                        )
                    )
                }
            }

            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(26.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Edit Group", tint = ShakuroTextMuted, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun QuickIconPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE5E9F2)),
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = ShakuroTextMuted, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun ShakuroStatusMiniCard(
    category: String,
    title: String,
    badgeText: String,
    badgeBg: Color,
    badgeTextColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE5E9F2)),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Circular status icon
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.PieChart, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = category,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp,
                        color = ShakuroTextMuted
                    )
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = ShakuroTextDark
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Pill badge
            Surface(
                shape = CircleShape,
                color = badgeBg,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp,
                        color = badgeTextColor
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ShakuroChecklistRow(
    task: TaskItem,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            // Circle Checkbox matching photo: blue outline when unchecked, gray filled with check when checked
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (task.isCompleted) 0.dp else 2.dp,
                        color = if (task.isCompleted) Color.Transparent else ShakuroBlue,
                        shape = CircleShape
                    )
                    .background(if (task.isCompleted) Color(0xFFCBD5E1) else Color.Transparent)
                    .clickable { onToggle() },
                contentAlignment = Alignment.Center
            ) {
                if (task.isCompleted) {
                    Icon(Icons.Default.Check, contentDescription = "Completed", tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }

            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.Medium,
                    fontSize = 14.sp,
                    color = if (task.isCompleted) ShakuroTextMuted else ShakuroTextDark,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Drag handle menu icon `≡`
        Icon(Icons.Default.Menu, contentDescription = "Reorder", tint = Color(0xFFD1D5DB), modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun ShakuroTimelineEventCard(
    category: String,
    title: String,
    timeRange: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE5E9F2)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 45.dp, top = 4.dp, bottom = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Left vertical colored accent bar (4.dp)
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(64.dp)
                    .background(accentColor)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = category,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp,
                        color = accentColor
                    )
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = ShakuroTextDark
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = timeRange,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        color = ShakuroTextMuted
                    )
                )
            }
        }
    }
}
