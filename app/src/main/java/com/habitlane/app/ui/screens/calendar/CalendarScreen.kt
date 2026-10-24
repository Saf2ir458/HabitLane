package com.habitlane.app.ui.screens.calendar

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TimeBlock
import com.habitlane.app.service.calendar.rememberCalendarPermissionLauncher
import com.habitlane.app.ui.components.CreateTimeBlockSheet
import com.habitlane.app.ui.components.EditTaskSheet
import com.habitlane.app.ui.components.EditTimeBlockSheet
import com.habitlane.app.ui.components.FixedBlockTimelineCard
import com.habitlane.app.ui.components.SwipeToDeleteRow
import com.habitlane.app.ui.components.TaskTimelineCard
import com.habitlane.app.ui.theme.CleanCyan
import com.habitlane.app.ui.theme.ElectricIndigo
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.SectionHeaderStyle
import com.habitlane.app.ui.theme.TextMutedSlate
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val extendedColors = HabitLaneTheme.extendedColors
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val requestCalendarPermission = rememberCalendarPermissionLauncher { isGranted ->
        if (isGranted) {
            viewModel.syncGoogleCalendar()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Calendar permission required to sync external events.")
            }
        }
    }

    var showCreateTimeBlockSheet by remember { mutableStateOf(false) }
    var editingTimeBlock by remember { mutableStateOf<TimeBlock?>(null) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }

    LaunchedEffect(uiState.syncStatus) {
        uiState.syncStatus?.let { status ->
            snackbarHostState.showSnackbar(status)
            viewModel.clearSyncStatus()
        }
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

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 18.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with Sync Cal & Add Block Buttons
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Calendar & Agenda",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 26.sp,
                                letterSpacing = (-0.6).sp
                            ),
                            color = extendedColors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Time-blocked lanes and synced events",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedSlate
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = extendedColors.surface,
                            border = BorderStroke(0.8.dp, extendedColors.divider),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(enabled = !uiState.isSyncing) { requestCalendarPermission() }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                if (uiState.isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = ElectricIndigo
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Sync,
                                        contentDescription = "Sync Cal",
                                        tint = ElectricIndigo,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = if (uiState.isSyncing) "Syncing..." else "Sync Cal",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = extendedColors.textPrimary
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = extendedColors.surface,
                            border = BorderStroke(0.8.dp, extendedColors.divider),
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable { showCreateTimeBlockSheet = true }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Time Block",
                                    tint = ElectricIndigo,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }

            // View Mode Selector Tabs: [DAY] [WEEK] [MONTH]
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = extendedColors.surface,
                    border = BorderStroke(0.5.dp, extendedColors.divider),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CalendarViewMode.entries.forEach { mode ->
                            val isSelected = uiState.viewMode == mode
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.setViewMode(mode) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) ElectricIndigo else Color.Transparent
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else TextMutedSlate
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Date Navigation Bar (< Date >)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = extendedColors.surface,
                    border = BorderStroke(0.5.dp, extendedColors.divider)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { viewModel.previousDate() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Previous",
                                tint = TextMutedSlate
                            )
                        }

                        val dateLabel = when (uiState.viewMode) {
                            CalendarViewMode.DAY -> uiState.selectedDate.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy"))
                            CalendarViewMode.WEEK -> {
                                val start = uiState.selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                                val end = start.plusDays(6)
                                "${start.format(DateTimeFormatter.ofPattern("d MMM"))} - ${end.format(DateTimeFormatter.ofPattern("d MMM yyyy"))}"
                            }
                            CalendarViewMode.MONTH -> uiState.selectedDate.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
                        }

                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = extendedColors.textPrimary,
                            fontSize = 15.sp
                        )

                        IconButton(onClick = { viewModel.nextDate() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Next",
                                tint = TextMutedSlate
                            )
                        }
                    }
                }
            }

            // WEEK VIEW: Interactive 7-day horizontal strip with event indicator dots
            if (uiState.viewMode == CalendarViewMode.WEEK) {
                item {
                    val monday = uiState.selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                    val weekDays = remember(monday) { (0..6).map { monday.plusDays(it.toLong()) } }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        weekDays.forEach { day ->
                            val isSelected = day == uiState.selectedDate
                            val isToday = day == LocalDate.now()
                            val hasEvents = day in uiState.datesWithEvents

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.selectDate(day) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) ElectricIndigo else extendedColors.surface,
                                border = BorderStroke(
                                    0.5.dp,
                                    if (isSelected) ElectricIndigo else if (isToday) CleanCyan else extendedColors.divider
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = day.format(DateTimeFormatter.ofPattern("EEE")).take(3),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) Color.White.copy(alpha = 0.85f) else TextMutedSlate,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = day.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) Color.White else extendedColors.textPrimary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    hasEvents && isSelected -> Color.White
                                                    hasEvents -> ElectricIndigo
                                                    else -> Color.Transparent
                                                }
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // MONTH VIEW: Full interactive monthly calendar grid with event indicator dots
            if (uiState.viewMode == CalendarViewMode.MONTH) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        MonthGrid(
                            selectedDate = uiState.selectedDate,
                            datesWithEvents = uiState.datesWithEvents,
                            onDateSelect = { viewModel.selectDate(it) }
                        )
                    }
                }
            }

            // Pinned All-Day / Multi-Hour Events Banner ([📌 All-Day: Event Title])
            if (uiState.pinnedAllDayBlocks.isNotEmpty()) {
                item {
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

            // DAY VIEW: Hourly Timeline Strip + Agenda
            if (uiState.viewMode == CalendarViewMode.DAY) {
                item {
                    DayHourlyTimelineStrip(
                        agendaItems = uiState.agendaItems,
                        onBlockClick = { editingTimeBlock = it },
                        onTaskClick = { editingTask = it }
                    )
                }
            }

            // Agenda List Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TODAY'S FLOW • ${uiState.selectedDate.format(DateTimeFormatter.ofPattern("MMM d").withLocale(java.util.Locale.US)).uppercase()}",
                        style = SectionHeaderStyle
                    )
                    Text(
                        text = "${uiState.agendaItems.size} items",
                        style = SectionHeaderStyle
                    )
                }
            }

            // Agenda Empty State or Borderless Agenda Rows with Swipe-to-Delete + Tap-to-Edit
            if (uiState.agendaItems.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = extendedColors.surface,
                            border = BorderStroke(0.5.dp, extendedColors.divider)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = TextMutedSlate,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "No scheduled blocks for this date",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = extendedColors.textPrimary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Tap + to add a time block or tap Sync Cal",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMutedSlate
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                items(
                    items = uiState.agendaItems,
                    key = { "${it.javaClass.simpleName}_${it.id}" },
                    contentType = { "agenda_card" }
                ) { item ->
                    when (item) {
                        is AgendaItem.BlockItem -> {
                            SwipeToDeleteRow(
                                onDelete = {
                                    val deleted = item.timeBlock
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
                                    timeBlock = item.timeBlock,
                                    onClick = { editingTimeBlock = item.timeBlock }
                                )
                            }
                        }

                        is AgendaItem.TaskScheduleItem -> {
                            SwipeToDeleteRow(
                                onDelete = {
                                    val deleted = item.task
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
                                    task = item.task,
                                    onToggle = { viewModel.toggleTask(item.task) },
                                    onClick = { editingTask = item.task }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayHourlyTimelineStrip(
    agendaItems: List<AgendaItem>,
    onBlockClick: (TimeBlock) -> Unit,
    onTaskClick: (TaskItem) -> Unit
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val zoneId = ZoneId.systemDefault()
    val hours = remember { (8..21).toList() }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        color = extendedColors.surface,
        border = BorderStroke(0.5.dp, extendedColors.divider)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            Text(
                text = "HOURLY TIMELINE",
                style = SectionHeaderStyle,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(hours) { hour ->
                    val hourLabel = when {
                        hour == 0 -> "12 AM"
                        hour < 12 -> "$hour AM"
                        hour == 12 -> "12 PM"
                        else -> "${hour - 12} PM"
                    }
                    val matchingItems = agendaItems.filter { item ->
                        if (item.timestamp <= 0L) false
                        else Instant.ofEpochMilli(item.timestamp).atZone(zoneId).hour == hour
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (matchingItems.isNotEmpty()) ElectricIndigo.copy(alpha = 0.12f) else extendedColors.pillBackground,
                        border = BorderStroke(
                            0.5.dp,
                            if (matchingItems.isNotEmpty()) ElectricIndigo.copy(alpha = 0.4f) else extendedColors.divider
                        ),
                        modifier = Modifier
                            .width(110.dp)
                            .clickable(enabled = matchingItems.isNotEmpty()) {
                                when (val first = matchingItems.firstOrNull()) {
                                    is AgendaItem.BlockItem -> onBlockClick(first.timeBlock)
                                    is AgendaItem.TaskScheduleItem -> onTaskClick(first.task)
                                    null -> {}
                                }
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = hourLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (matchingItems.isNotEmpty()) ElectricIndigo else TextMutedSlate,
                                fontSize = 11.sp
                            )
                            if (matchingItems.isEmpty()) {
                                Text(
                                    text = "Open lane",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMutedSlate.copy(alpha = 0.6f),
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            } else {
                                Text(
                                    text = matchingItems.first().title,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = extendedColors.textPrimary,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthGrid(
    selectedDate: LocalDate,
    datesWithEvents: Set<LocalDate>,
    onDateSelect: (LocalDate) -> Unit
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val firstDayOfMonth = selectedDate.withDayOfMonth(1)
    val dayOfWeek = firstDayOfMonth.dayOfWeek.value // 1 = Monday, 7 = Sunday
    val daysInMonth = selectedDate.lengthOfMonth()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = extendedColors.surface,
        border = BorderStroke(0.5.dp, extendedColors.divider)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextMutedSlate,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val totalCells = ((dayOfWeek - 1) + daysInMonth + 6) / 7 * 7
            for (row in 0 until (totalCells / 7)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = row * 7 + col
                        val dayNumber = cellIndex - (dayOfWeek - 1) + 1

                        if (dayNumber in 1..daysInMonth) {
                            val currentDate = firstDayOfMonth.withDayOfMonth(dayNumber)
                            val isSelected = currentDate == selectedDate
                            val isToday = currentDate == LocalDate.now()
                            val hasEvents = currentDate in datesWithEvents

                            Column(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            isSelected -> ElectricIndigo
                                            isToday -> extendedColors.pillBackground
                                            else -> Color.Transparent
                                        }
                                    )
                                    .clickable { onDateSelect(currentDate) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = dayNumber.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Normal,
                                    color = when {
                                        isSelected -> Color.White
                                        isToday -> CleanCyan
                                        else -> extendedColors.textPrimary
                                    }
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                hasEvents && isSelected -> Color.White
                                                hasEvents -> ElectricIndigo
                                                else -> Color.Transparent
                                            }
                                        )
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.size(38.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}
