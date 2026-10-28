package com.habitlane.app.ui.screens.calendar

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TimeBlock
import com.habitlane.app.service.calendar.rememberCalendarPermissionLauncher
import com.habitlane.app.ui.components.CompactMetadataPill
import com.habitlane.app.ui.components.CreateTimeBlockSheet
import com.habitlane.app.ui.components.DiagonalHatchedFreeSlotCard
import com.habitlane.app.ui.components.EditTaskSheet
import com.habitlane.app.ui.components.EditTimeBlockSheet
import com.habitlane.app.ui.components.GoogleTasksCheckbox
import com.habitlane.app.ui.components.ObsidianGlassIconButton
import com.habitlane.app.ui.components.ObsidianTopStageBox
import com.habitlane.app.ui.components.SwipeToDeleteRow
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.SectionHeaderStyle
import com.habitlane.app.ui.theme.TextMutedSlate
import kotlinx.coroutines.launch
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import com.habitlane.app.ui.components.springPressScale
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

private val timelineHourMinuteFormatter = DateTimeFormatter.ofPattern("hh:mm")
private val timelineAmPmFormatter = DateTimeFormatter.ofPattern("a")
private val timelineFullTimeFormatter = DateTimeFormatter.ofPattern("hh:mm a")
private val calendarMonthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")
private val calendarShortDayFormatter = DateTimeFormatter.ofPattern("EEE")
private val calendarShortMonthDayFormatter = DateTimeFormatter.ofPattern("MMM d").withLocale(Locale.US)

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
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

    val currentNowTime = remember { LocalTime.now() }
    val currentSlotHourStr = remember(currentNowTime) {
        currentNowTime.format(timelineHourMinuteFormatter)
    }
    val currentSlotAmPmStr = remember(currentNowTime) {
        currentNowTime.format(timelineAmPmFormatter)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 136.dp)
        ) {
            // ── 1. Obsidian Top Stage + Curved White Bottom Sheet Top Lip ──
            item(key = "calendar_obsidian_top_stage") {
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
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Top Bar: Sync Button on Left | Centered "Timeline" Title | '+' Button on Right
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                if (uiState.isSyncing) {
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
                                        icon = Icons.Default.Sync,
                                        contentDescription = "Sync Cal",
                                        onClick = { requestCalendarPermission() }
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "Timeline",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 22.sp,
                                            letterSpacing = (-0.4).sp
                                        ),
                                        color = DeepInk
                                    )
                                    Text(
                                        text = "Time-blocked schedule & calendar",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.5.sp
                                        ),
                                        color = TextMutedSlate
                                    )
                                }

                                ObsidianGlassIconButton(
                                    icon = Icons.Default.Add,
                                    contentDescription = "Add Time Block",
                                    onClick = { showCreateTimeBlockSheet = true }
                                )
                            }

                            // Soft Light Mode Segmented View Mode Selector: [DAY] [WEEK] [MONTH]
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFE9ECF2),
                                border = BorderStroke(1.dp, Color(0xFFE1E5ED)),
                                modifier = Modifier.fillMaxWidth()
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
                                                .clip(RoundedCornerShape(50))
                                                .clickable { viewModel.setViewMode(mode) },
                                            shape = RoundedCornerShape(50),
                                            color = if (isSelected) Color.White else Color.Transparent,
                                            shadowElevation = if (isSelected) 1.dp else 0.dp
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = mode.name,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) DeepInk else TextMutedSlate,
                                                    fontSize = 11.5.sp
                                                )
                                            }
                                        }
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
                                    .padding(top = 20.dp, bottom = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                // Month / Date Navigation Row (`< October 2026 >`)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White,
                                        border = BorderStroke(1.dp, Color(0xFFE6E8EE)),
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .clickable { viewModel.previousDate() }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = "Previous",
                                                tint = DeepInk,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    val dateLabel = remember(uiState.selectedDate) {
                                        uiState.selectedDate.format(calendarMonthYearFormatter)
                                    }

                                    Text(
                                        text = dateLabel,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 18.sp,
                                            letterSpacing = (-0.3).sp
                                        ),
                                        color = DeepInk
                                    )

                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White,
                                        border = BorderStroke(1.dp, Color(0xFFE6E8EE)),
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .clickable { viewModel.nextDate() }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = "Next",
                                                tint = DeepInk,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                // Soft Tonal 7-Column Week Strip (Active Date in Warm Coral Circle — Image 7)
                                if (uiState.viewMode != CalendarViewMode.MONTH) {
                                    val monday = uiState.selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                                    val weekDays = remember(monday) { (0..6).map { monday.plusDays(it.toLong()) } }
                                    val todayDate = remember { LocalDate.now() }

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
                                            weekDays.forEach { day ->
                                                val isSelected = day == uiState.selectedDate
                                                val isToday = day == todayDate
                                                val hasEvents = day in uiState.datesWithEvents
                                                val dayInteractionSource = remember(day) { MutableInteractionSource() }
                                                val dayLetter = remember(day) {
                                                    day.format(calendarShortDayFormatter).take(1)
                                                }
                                                val circleBgColor by animateColorAsState(
                                                    targetValue = when {
                                                        isSelected -> Color(0xFFF07855)
                                                        isToday -> Color(0xFFEBEEF4)
                                                        else -> Color.Transparent
                                                    },
                                                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                                                    label = "calDayCircleBg"
                                                )
                                                val circleScale by animateFloatAsState(
                                                    targetValue = if (isSelected) 1.05f else 1f,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                                        stiffness = Spring.StiffnessMedium
                                                    ),
                                                    label = "calDayCircleScale"
                                                )

                                                Column(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .springPressScale(interactionSource = dayInteractionSource, pressedScale = 0.88f)
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .clickable(
                                                            interactionSource = dayInteractionSource,
                                                            indication = null
                                                        ) { viewModel.selectDate(day) }
                                                        .padding(vertical = 2.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = dayLetter,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 12.sp
                                                        ),
                                                        color = if (isSelected) DeepInk else TextMutedSlate
                                                    )

                                                    Box(
                                                        modifier = Modifier
                                                            .size(36.dp)
                                                            .graphicsLayer {
                                                                scaleX = circleScale
                                                                scaleY = circleScale
                                                            }
                                                            .clip(CircleShape)
                                                            .background(circleBgColor),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = day.dayOfMonth.toString(),
                                                            style = MaterialTheme.typography.titleSmall.copy(
                                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                                                fontSize = 14.sp
                                                            ),
                                                            color = if (isSelected) Color.White else DeepInk
                                                        )
                                                    }

                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (hasEvents || isSelected) Color(0xFFF07855) else Color.Transparent
                                                            )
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

            // MONTH VIEW: Full interactive monthly calendar grid with event indicator dots
            if (uiState.viewMode == CalendarViewMode.MONTH) {
                item(key = "calendar_month_grid") {
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                        MonthGrid(
                            selectedDate = uiState.selectedDate,
                            datesWithEvents = uiState.datesWithEvents,
                            onDateSelect = { viewModel.selectDate(it) }
                        )
                    }
                }
            }

            // Pinned All-Day / Multi-Hour Events Banner
            if (uiState.pinnedAllDayBlocks.isNotEmpty()) {
                item(key = "pinned_all_day_blocks") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        uiState.pinnedAllDayBlocks.forEach { block ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { editingTimeBlock = block },
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF3F4F7),
                                border = BorderStroke(1.dp, Color(0xFFE4E7EE))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = DeepInk,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "All-Day: ${block.title}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DeepInk,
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

            // DAY VIEW: Compact Hourly Timeline Strip
            if (uiState.viewMode == CalendarViewMode.DAY) {
                item(key = "day_hourly_strip") {
                    DayHourlyTimelineStrip(
                        agendaItems = uiState.agendaItems,
                        onBlockClick = { editingTimeBlock = it },
                        onTaskClick = { editingTask = it }
                    )
                }
            }

            // Agenda Section Header
            item(key = "agenda_flow_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TODAY'S FLOW • ${uiState.selectedDate.format(calendarShortMonthDayFormatter).uppercase()}",
                        style = SectionHeaderStyle
                    )
                    Text(
                        text = "${uiState.agendaItems.size} items",
                        style = SectionHeaderStyle
                    )
                }
            }

            // ── 2. Left Time Gutter + Right Plush Tonal Event Cards ──────────
            if (uiState.agendaItems.isNotEmpty()) {
                items(
                    items = uiState.agendaItems,
                    key = { "${it.javaClass.simpleName}_${it.id}" },
                    contentType = { "agenda_card" }
                ) { item ->
                    val itemModifier = Modifier.animateItem(
                        fadeInSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing),
                        fadeOutSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
                        placementSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                    when (item) {
                        is AgendaItem.BlockItem -> {
                            SwipeToDeleteRow(
                                modifier = itemModifier,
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
                                TimelineGutterBlockRow(
                                    timeBlock = item.timeBlock,
                                    onClick = { editingTimeBlock = item.timeBlock }
                                )
                            }
                        }

                        is AgendaItem.TaskScheduleItem -> {
                            SwipeToDeleteRow(
                                modifier = itemModifier,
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
                                TimelineGutterTaskRow(
                                    task = item.task,
                                    onToggle = { viewModel.toggleTask(item.task) },
                                    onClick = { editingTask = item.task }
                                )
                            }
                        }
                    }
                }
            }

            // ── 3. Diagonal-Hatched Open Time Slot with Live Jet-Black Playhead Line ──
            item(key = "diagonal_hatched_open_slot") {
                DiagonalHatchedFreeSlotCard(
                    timeLabel = currentSlotHourStr,
                    amPmLabel = currentSlotAmPmStr,
                    slotTitle = if (uiState.agendaItems.isEmpty()) "No Task Scheduled" else "Open Slot",
                    slotSubtitle = "Tap + to add time block",
                    onClick = { showCreateTimeBlockSheet = true }
                )
            }
        }
    }
}

/**
 * 2-Column Architectural Timeline Row for TimeBlocks:
 * Left 56.dp Time Gutter (`09:00` / `AM`) + Right 22.dp Rounded Tonal Card.
 */
@Composable
private fun TimelineGutterBlockRow(
    timeBlock: TimeBlock,
    onClick: () -> Unit
) {
    val zoneId = remember { ZoneId.systemDefault() }
    val startZdt = remember(timeBlock.startTimestamp) {
        Instant.ofEpochMilli(timeBlock.startTimestamp).atZone(zoneId)
    }
    val endZdt = remember(timeBlock.endTimestamp) {
        Instant.ofEpochMilli(timeBlock.endTimestamp).atZone(zoneId)
    }
    val timeLabel = remember(startZdt) { startZdt.format(timelineHourMinuteFormatter) }
    val amPmLabel = remember(startZdt) { startZdt.format(timelineAmPmFormatter) }
    val rangeText = remember(startZdt, endZdt) {
        "${startZdt.format(timelineFullTimeFormatter)} - ${endZdt.format(timelineFullTimeFormatter)}"
    }
    val durationMinutes = remember(timeBlock.startTimestamp, timeBlock.endTimestamp) {
        ((timeBlock.endTimestamp - timeBlock.startTimestamp) / 60_000L).coerceAtLeast(1L)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .width(56.dp)
                .padding(top = 12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = timeLabel,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    letterSpacing = (-0.2).sp
                ),
                color = DeepInk
            )
            Text(
                text = amPmLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = TextMutedSlate
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = DeepInk)
                ) { onClick() },
            shape = RoundedCornerShape(22.dp),
            color = if (!timeBlock.isLocalOnly) Color(0xFFEAECEF) else Color(0xFFF3F4F7),
            border = BorderStroke(1.dp, Color(0xFFE4E7EE))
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
                        text = timeBlock.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.25).sp
                        ),
                        color = DeepInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    CompactMetadataPill(
                        text = timeBlock.category.ifBlank { "Block" },
                        containerColor = Color.White.copy(alpha = 0.8f),
                        contentColor = DeepInk,
                        borderColor = Color(0xFFD2D6DF)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = Color(0xFF5A606D),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "$rangeText (${durationMinutes}m)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF5A606D)
                        )
                    )
                }
            }
        }
    }
}

/**
 * 2-Column Architectural Timeline Row for Scheduled Tasks:
 * Left 56.dp Time Gutter (`10:00` / `AM`) + Right 22.dp Rounded Tonal Card.
 */
@Composable
private fun TimelineGutterTaskRow(
    task: TaskItem,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val zoneId = remember { ZoneId.systemDefault() }
    val startZdt = remember(task.scheduledTime) {
        task.scheduledTime?.let { Instant.ofEpochMilli(it).atZone(zoneId) }
    }
    val timeLabel = remember(startZdt) {
        startZdt?.format(timelineHourMinuteFormatter) ?: "Any"
    }
    val amPmLabel = remember(startZdt) {
        startZdt?.format(timelineAmPmFormatter) ?: "Time"
    }
    val rangeText = remember(startZdt, task.durationMinutes) {
        if (startZdt != null) {
            val endZdt = startZdt.plusMinutes(task.durationMinutes.toLong())
            "${startZdt.format(timelineFullTimeFormatter)} - ${endZdt.format(timelineFullTimeFormatter)}"
        } else {
            "${task.durationMinutes} mins focus"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .width(56.dp)
                .padding(top = 12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = timeLabel,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    letterSpacing = (-0.2).sp
                ),
                color = DeepInk
            )
            Text(
                text = amPmLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = TextMutedSlate
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = DeepInk)
                ) { onClick() },
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFFF3F4F7),
            border = BorderStroke(1.dp, Color(0xFFE4E7EE))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.25).sp
                        ),
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                        color = if (task.isCompleted) TextMutedSlate else DeepInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = Color(0xFF5A606D),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = rangeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF5A606D)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                GoogleTasksCheckbox(
                    checked = task.isCompleted,
                    onCheckedChange = onToggle,
                    checkedColor = DeepInk,
                    uncheckedBorderColor = DeepInk
                )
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
    val zoneId = ZoneId.systemDefault()
    val hours = remember { (8..21).toList() }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFF3F4F7),
        border = BorderStroke(1.dp, Color(0xFFE4E7EE))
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
                        shape = RoundedCornerShape(14.dp),
                        color = if (matchingItems.isNotEmpty()) DeepInk else Color.White,
                        border = BorderStroke(
                            1.dp,
                            if (matchingItems.isNotEmpty()) DeepInk else Color(0xFFE2E5EC)
                        ),
                        modifier = Modifier
                            .width(112.dp)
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
                                fontWeight = FontWeight.Bold,
                                color = if (matchingItems.isNotEmpty()) Color.White.copy(alpha = 0.78f) else TextMutedSlate,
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
                                    color = Color.White,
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
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFF3F4F7),
        border = BorderStroke(1.dp, Color(0xFFE4E7EE))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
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
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isSelected -> DeepInk
                                            isToday -> Color.White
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
                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                    color = when {
                                        isSelected -> Color.White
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
                                                hasEvents -> DeepInk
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
