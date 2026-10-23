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
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.ui.components.CreateTimeBlockSheet
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.SectionHeaderStyle
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

private val M3SurfaceContainer = Color(0xFF13151B)
private val M3SurfaceSheet = Color(0xFF13151B)
private val M3SurfaceContainerHighest = Color(0xFF1A1D24)
private val M3Primary = Color(0xFF4F46E5)
private val M3Cyan = Color(0xFF38BDF8)
private val M3Error = Color(0xFFF43F5E)
private val M3TextPrimary = Color(0xFFF8FAFC)
private val M3TextSecondary = Color(0xFF94A3B8)
private val M3TextTertiary = Color(0xFF64748B)

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val extendedColors = HabitLaneTheme.extendedColors

    var showCreateTimeBlockSheet by remember { mutableStateOf(false) }
    var selectedItemForDetails by remember { mutableStateOf<AgendaItem?>(null) }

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

    if (selectedItemForDetails != null) {
        val item = selectedItemForDetails!!
        AlertDialog(
            onDismissRequest = { selectedItemForDetails = null },
            containerColor = M3SurfaceSheet,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = M3TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (item is AgendaItem.BlockItem) {
                        Text(
                            text = "Category: ${item.timeBlock.category}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = M3Cyan
                        )
                        Text(
                            text = if (item.timeBlock.isLocalOnly) {
                                "Would you like to delete this time block from your calendar?"
                            } else {
                                "This is a synced external Google Calendar event."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = M3TextSecondary
                        )
                    } else if (item is AgendaItem.TaskScheduleItem) {
                        Text(
                            text = "Scheduled Task: ${item.task.durationMinutes} min",
                            style = MaterialTheme.typography.bodyMedium,
                            color = M3TextSecondary
                        )
                    }
                }
            },
            confirmButton = {
                if (item is AgendaItem.BlockItem && item.timeBlock.isLocalOnly) {
                    Button(
                        onClick = {
                            viewModel.deleteTimeBlock(item.timeBlock.id)
                            selectedItemForDetails = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = M3Error),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Delete Block", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    Button(
                        onClick = { selectedItemForDetails = null },
                        colors = ButtonDefaults.buttonColors(containerColor = M3Primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Close", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            dismissButton = {
                if (item is AgendaItem.BlockItem && item.timeBlock.isLocalOnly) {
                    TextButton(onClick = { selectedItemForDetails = null }) {
                        Text("Cancel", color = M3TextSecondary)
                    }
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = extendedColors.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateTimeBlockSheet = true },
                containerColor = M3Primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 88.dp)
                    .shadow(elevation = 6.dp, shape = CircleShape)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add TimeBlock")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, top = 20.dp, end = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with Sync Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Calendar & Agenda",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 24.sp
                            ),
                            color = M3TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Time-blocked lanes and synced events",
                            style = MaterialTheme.typography.bodySmall,
                            color = M3TextSecondary
                        )
                    }

                    // Sync Button
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = M3SurfaceContainer,
                        modifier = Modifier.clickable { viewModel.syncGoogleCalendar() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Sync",
                                tint = M3Cyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (uiState.isSyncing) "Syncing..." else "Sync Cal",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = M3Cyan
                            )
                        }
                    }
                }
            }

            // View Mode Selector Tabs: [Day] [Week] [Month]
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = M3SurfaceContainer,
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
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.setViewMode(mode) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) M3Primary else Color.Transparent
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else M3TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Date Navigation Bar (< Date >)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = M3SurfaceContainer),
                    border = null,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { viewModel.previousDate() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Previous",
                                tint = M3TextSecondary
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
                            color = M3TextPrimary,
                            fontSize = 15.sp
                        )

                        IconButton(onClick = { viewModel.nextDate() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Next",
                                tint = M3TextSecondary
                            )
                        }
                    }
                }
            }

            // WEEK VIEW STRIP
            if (uiState.viewMode == CalendarViewMode.WEEK) {
                item {
                    val monday = uiState.selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                    val weekDays = remember(monday) { (0..6).map { monday.plusDays(it.toLong()) } }

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = weekDays,
                            key = { it.toString() },
                            contentType = { "weekday_item" }
                        ) { day ->
                            val isSelected = day == uiState.selectedDate
                            val isToday = day == LocalDate.now()

                            Surface(
                                modifier = Modifier
                                    .width(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.selectDate(day) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) M3Primary else if (isToday) M3SurfaceContainerHighest else M3SurfaceContainer
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = day.format(DateTimeFormatter.ofPattern("EEE")).take(2),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) Color.White else M3TextSecondary,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = day.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) Color.White else M3TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // MONTH VIEW GRID
            if (uiState.viewMode == CalendarViewMode.MONTH) {
                item {
                    MonthGrid(
                        selectedDate = uiState.selectedDate,
                        onDateSelect = { viewModel.selectDate(it) }
                    )
                }
            }

            // Agenda List Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Agenda & Schedule",
                        style = SectionHeaderStyle
                    )
                    Text(
                        text = "${uiState.agendaItems.size} items",
                        style = SectionHeaderStyle
                    )
                }
            }

            // Pinned All-Day / Long Events Header Chips
            if (uiState.pinnedAllDayBlocks.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        uiState.pinnedAllDayBlocks.forEach { block ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedItemForDetails = AgendaItem.BlockItem(block) },
                                shape = RoundedCornerShape(12.dp),
                                color = M3SurfaceContainer,
                                border = BorderStroke(1.dp, Color(0xFF2B2D30))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "📌",
                                        fontSize = 13.sp
                                    )
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = M3Cyan,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "All-Day / TBD: ${block.title}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = M3TextPrimary,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Agenda Empty State
            if (uiState.agendaItems.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = M3SurfaceContainer),
                        border = null,
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                                    tint = M3TextTertiary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "No scheduled blocks for this day",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = M3TextSecondary
                                )
                                Text(
                                    text = "Tap + to add a time block or sync your calendar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = M3TextTertiary
                                )
                            }
                        }
                    }
                }
            }

            // Agenda Items List
            items(
                items = uiState.agendaItems,
                key = { "${it.javaClass.simpleName}_${it.id}" },
                contentType = { "agenda_card" }
            ) { item ->
                AgendaCard(
                    item = item,
                    onClick = { selectedItemForDetails = item }
                )
            }
        }
    }
}

@Composable
private fun MonthGrid(
    selectedDate: LocalDate,
    onDateSelect: (LocalDate) -> Unit
) {
    val firstDayOfMonth = selectedDate.withDayOfMonth(1)
    val dayOfWeek = firstDayOfMonth.dayOfWeek.value // 1 = Monday, 7 = Sunday
    val daysInMonth = selectedDate.lengthOfMonth()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = M3SurfaceContainer),
        border = null,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            // Day name labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = M3TextTertiary,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar matrix: 5-6 weeks of 7 days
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

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) M3Primary
                                        else if (isToday) M3SurfaceContainerHighest
                                        else Color.Transparent
                                    )
                                    .clickable { onDateSelect(currentDate) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayNumber.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else if (isToday) M3Cyan else M3TextPrimary
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.size(34.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun AgendaCard(
    item: AgendaItem,
    onClick: (() -> Unit)? = null
) {
    val itemColor = runCatching { Color(android.graphics.Color.parseColor(item.colorHex)) }
        .getOrDefault(M3Cyan)

    val timeString = if (item.timestamp > 0) {
        Instant.ofEpochMilli(item.timestamp).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("hh:mm a"))
    } else "Flexible"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clip(RoundedCornerShape(16.dp)).clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = itemColor)
                    ) { onClick() }
                } else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = M3SurfaceContainer),
        border = null,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 14.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Clean vertical colored pill bar on the left edge (4dp width)
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(itemColor)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = M3TextPrimary,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = M3TextTertiary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.labelSmall,
                        color = M3TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            // Duration Pill
            Surface(
                shape = CircleShape,
                color = M3SurfaceContainerHighest
            ) {
                Text(
                    text = item.durationText,
                    style = MaterialTheme.typography.labelSmall,
                    color = M3TextSecondary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
    }
}
