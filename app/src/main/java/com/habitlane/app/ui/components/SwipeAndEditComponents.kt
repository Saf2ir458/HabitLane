package com.habitlane.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.data.local.entity.Habit
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TimeBlock
import com.habitlane.app.ui.theme.ElectricIndigo
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.SoftCrimson
import com.habitlane.app.ui.theme.TextMutedSlate
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Wraps any Task, Habit, Routine, or TimeBlock row in Material 3 SwipeToDismissBox.
 * Swiping right-to-left reveals a surgical crimson background with a trash icon and triggers [onDelete].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDeleteRow(
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        }
    )

    val isSwiping by remember(dismissState) {
        androidx.compose.runtime.derivedStateOf {
            dismissState.targetValue == SwipeToDismissBoxValue.EndToStart ||
                dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier.fillMaxWidth(),
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            if (isSwiping) {
                val bgColor by animateColorAsState(
                    targetValue = SoftCrimson,
                    label = "swipeDeleteBg"
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 5.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(bgColor)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Item",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.fillMaxSize())
            }
        },
        content = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(extendedColors.canvas)
            ) {
                content()
            }
        }
    )
}

/**
 * Edit Task Bottom Sheet: change title, scheduled time, duration, priority, notes, or delete.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskSheet(
    task: TaskItem,
    onDismiss: () -> Unit,
    onSave: (TaskItem) -> Unit,
    onDelete: (TaskItem) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = HabitLaneTheme.extendedColors
    val zoneId = ZoneId.systemDefault()

    val existingDateTime = remember(task.scheduledTime) {
        task.scheduledTime?.let { Instant.ofEpochMilli(it).atZone(zoneId).toLocalDateTime() }
    }

    var title by remember(task) { mutableStateOf(task.title) }
    var notes by remember(task) { mutableStateOf(task.notes ?: "") }
    var durationMinutes by remember(task) { mutableIntStateOf(task.durationMinutes) }
    var priority by remember(task) { mutableIntStateOf(task.priority) }
    var scheduledDate by remember(task) { mutableStateOf(existingDateTime?.toLocalDate() ?: LocalDate.now()) }
    var hasScheduledTime by remember(task) { mutableStateOf(task.scheduledTime != null) }
    var scheduledHour by remember(task) { mutableIntStateOf(existingDateTime?.hour ?: 9) }
    var scheduledMinute by remember(task) { mutableIntStateOf((existingDateTime?.minute ?: 0) / 15 * 15) }

    val timeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a") }
    val durationOptions = listOf(5, 15, 30, 45, 60, 90)
    val priorityOptions = listOf(1 to "Low", 2 to "Medium", 3 to "High")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extendedColors.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(TextMutedSlate.copy(alpha = 0.4f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .imePadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Edit Task",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        letterSpacing = (-0.5).sp
                    ),
                    color = extendedColors.textPrimary
                )

                IconButton(
                    onClick = {
                        onDelete(task)
                        onDismiss()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Task",
                        tint = SoftCrimson
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task Title", color = TextMutedSlate) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extendedColors.pillBackground,
                    unfocusedContainerColor = extendedColors.pillBackground,
                    focusedBorderColor = ElectricIndigo,
                    unfocusedBorderColor = extendedColors.divider,
                    focusedTextColor = extendedColors.textPrimary,
                    unfocusedTextColor = extendedColors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)", color = TextMutedSlate) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extendedColors.pillBackground,
                    unfocusedContainerColor = extendedColors.pillBackground,
                    focusedBorderColor = ElectricIndigo,
                    unfocusedBorderColor = extendedColors.divider,
                    focusedTextColor = extendedColors.textPrimary,
                    unfocusedTextColor = extendedColors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Scheduled Date Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DATE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                            color = TextMutedSlate
                        )
                    )
                    val isToday = scheduledDate == LocalDate.now()
                    val isTomorrow = scheduledDate == LocalDate.now().plusDays(1)
                    val dateLabel = when {
                        isToday -> "Today"
                        isTomorrow -> "Tomorrow"
                        else -> scheduledDate.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
                    }
                    Text(
                        text = dateLabel,
                        color = ElectricIndigo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isToday = scheduledDate == LocalDate.now()
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { scheduledDate = LocalDate.now() },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isToday) ElectricIndigo else extendedColors.pillBackground
                    ) {
                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Today",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isToday) Color.White else TextMutedSlate
                                )
                            )
                        }
                    }

                    val isTomorrow = scheduledDate == LocalDate.now().plusDays(1)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { scheduledDate = LocalDate.now().plusDays(1) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isTomorrow) ElectricIndigo else extendedColors.pillBackground
                    ) {
                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Tomorrow",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isTomorrow) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isTomorrow) Color.White else TextMutedSlate
                                )
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = extendedColors.pillBackground
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { scheduledDate = scheduledDate.minusDays(1) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Prev Day", tint = TextMutedSlate, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = scheduledDate.format(DateTimeFormatter.ofPattern("MMM d")),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = extendedColors.textPrimary,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = { scheduledDate = scheduledDate.plusDays(1) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Next Day", tint = TextMutedSlate, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Scheduled Time Controls
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SCHEDULED TIME",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                            color = TextMutedSlate
                        )
                    )
                    TextButton(onClick = { hasScheduledTime = !hasScheduledTime }) {
                        Text(
                            text = if (hasScheduledTime) "Clear Time" else "Set Time",
                            color = ElectricIndigo,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (hasScheduledTime) {
                    val previewTime = LocalTime.of(scheduledHour, scheduledMinute)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extendedColors.pillBackground,
                        border = BorderStroke(0.5.dp, extendedColors.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = ElectricIndigo,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = previewTime.format(timeFormatter),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp
                                    ),
                                    color = extendedColors.textPrimary
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { scheduledHour = if (scheduledHour == 0) 23 else scheduledHour - 1 },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Hour -", tint = TextMutedSlate, modifier = Modifier.size(16.dp))
                                }
                                Text("Hr", style = MaterialTheme.typography.labelSmall, color = TextMutedSlate)
                                IconButton(
                                    onClick = { scheduledHour = (scheduledHour + 1) % 24 },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Hour +", tint = TextMutedSlate, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                IconButton(
                                    onClick = { scheduledMinute = if (scheduledMinute == 0) 45 else scheduledMinute - 15 },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Min -", tint = TextMutedSlate, modifier = Modifier.size(16.dp))
                                }
                                Text("Min", style = MaterialTheme.typography.labelSmall, color = TextMutedSlate)
                                IconButton(
                                    onClick = { scheduledMinute = (scheduledMinute + 15) % 60 },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Min +", tint = TextMutedSlate, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Duration Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "DURATION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        color = TextMutedSlate
                    )
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(durationOptions) { mins ->
                        val isSelected = durationMinutes == mins
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { durationMinutes = mins },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) ElectricIndigo else extendedColors.pillBackground
                        ) {
                            Text(
                                text = "${mins}m",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else TextMutedSlate
                                ),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Priority Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PRIORITY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        color = TextMutedSlate
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    priorityOptions.forEach { (prio, label) ->
                        val isSelected = priority == prio
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { priority = prio },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) ElectricIndigo else extendedColors.pillBackground
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else TextMutedSlate
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = TextMutedSlate)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            val targetDate = scheduledDate
                            val newScheduledMillis = if (hasScheduledTime) {
                                LocalDateTime.of(targetDate, LocalTime.of(scheduledHour, scheduledMinute))
                                    .atZone(zoneId)
                                    .toInstant()
                                    .toEpochMilli()
                            } else null

                            onSave(
                                task.copy(
                                    title = title.trim(),
                                    notes = notes.trim().ifBlank { null },
                                    durationMinutes = durationMinutes,
                                    priority = priority,
                                    scheduledTime = newScheduledMillis
                                )
                            )
                            onDismiss()
                        }
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricIndigo),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Changes", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/**
 * Edit Time Block Bottom Sheet: change title, start time, duration, category, or delete.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTimeBlockSheet(
    timeBlock: TimeBlock,
    onDismiss: () -> Unit,
    onSave: (TimeBlock) -> Unit,
    onDelete: (TimeBlock) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = HabitLaneTheme.extendedColors
    val zoneId = ZoneId.systemDefault()

    val startDateTime = remember(timeBlock.startTimestamp) {
        Instant.ofEpochMilli(timeBlock.startTimestamp).atZone(zoneId).toLocalDateTime()
    }
    val initialDuration = remember(timeBlock.startTimestamp, timeBlock.endTimestamp) {
        ((timeBlock.endTimestamp - timeBlock.startTimestamp) / 60_000L).toInt().coerceAtLeast(15)
    }

    var title by remember(timeBlock) { mutableStateOf(timeBlock.title) }
    var category by remember(timeBlock) { mutableStateOf(timeBlock.category) }
    var blockDate by remember(timeBlock) { mutableStateOf(startDateTime.toLocalDate()) }
    var startHour by remember(timeBlock) { mutableIntStateOf(startDateTime.hour) }
    var startMinute by remember(timeBlock) { mutableIntStateOf(startDateTime.minute / 15 * 15) }
    var durationMinutes by remember(timeBlock) { mutableIntStateOf(initialDuration) }

    val timeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a") }
    val durationPresets = listOf(30, 60, 90, 120, 180)
    val categories = listOf("Personal", "Study / Work", "Health / Fitness", "Leisure / Family")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extendedColors.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(TextMutedSlate.copy(alpha = 0.4f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .imePadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Edit Time Block",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        letterSpacing = (-0.5).sp
                    ),
                    color = extendedColors.textPrimary
                )

                IconButton(
                    onClick = {
                        onDelete(timeBlock)
                        onDismiss()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Time Block",
                        tint = SoftCrimson
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Block Title", color = TextMutedSlate) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extendedColors.pillBackground,
                    unfocusedContainerColor = extendedColors.pillBackground,
                    focusedBorderColor = ElectricIndigo,
                    unfocusedBorderColor = extendedColors.divider,
                    focusedTextColor = extendedColors.textPrimary,
                    unfocusedTextColor = extendedColors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Scheduled Date Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DATE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                            color = TextMutedSlate
                        )
                    )
                    val isToday = blockDate == LocalDate.now()
                    val isTomorrow = blockDate == LocalDate.now().plusDays(1)
                    val dateLabel = when {
                        isToday -> "Today"
                        isTomorrow -> "Tomorrow"
                        else -> blockDate.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
                    }
                    Text(
                        text = dateLabel,
                        color = ElectricIndigo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isToday = blockDate == LocalDate.now()
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { blockDate = LocalDate.now() },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isToday) ElectricIndigo else extendedColors.pillBackground
                    ) {
                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Today",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isToday) Color.White else TextMutedSlate
                                )
                            )
                        }
                    }

                    val isTomorrow = blockDate == LocalDate.now().plusDays(1)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { blockDate = LocalDate.now().plusDays(1) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isTomorrow) ElectricIndigo else extendedColors.pillBackground
                    ) {
                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Tomorrow",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isTomorrow) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isTomorrow) Color.White else TextMutedSlate
                                )
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = extendedColors.pillBackground
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { blockDate = blockDate.minusDays(1) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Prev Day", tint = TextMutedSlate, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = blockDate.format(DateTimeFormatter.ofPattern("MMM d")),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = extendedColors.textPrimary,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = { blockDate = blockDate.plusDays(1) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Next Day", tint = TextMutedSlate, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Start Time Stepper
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "START TIME",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        color = TextMutedSlate
                    )
                )
                val previewStart = LocalTime.of(startHour, startMinute)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extendedColors.pillBackground,
                    border = BorderStroke(0.5.dp, extendedColors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = ElectricIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = previewStart.format(timeFormatter),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                ),
                                color = extendedColors.textPrimary
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { startHour = if (startHour == 0) 23 else startHour - 1 },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Hour -", tint = TextMutedSlate, modifier = Modifier.size(16.dp))
                            }
                            Text("Hr", style = MaterialTheme.typography.labelSmall, color = TextMutedSlate)
                            IconButton(
                                onClick = { startHour = (startHour + 1) % 24 },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Hour +", tint = TextMutedSlate, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = { startMinute = if (startMinute == 0) 45 else startMinute - 15 },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Min -", tint = TextMutedSlate, modifier = Modifier.size(16.dp))
                            }
                            Text("Min", style = MaterialTheme.typography.labelSmall, color = TextMutedSlate)
                            IconButton(
                                onClick = { startMinute = (startMinute + 15) % 60 },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Min +", tint = TextMutedSlate, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Duration Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "DURATION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        color = TextMutedSlate
                    )
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(durationPresets) { mins ->
                        val isSelected = durationMinutes == mins
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { durationMinutes = mins },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) ElectricIndigo else extendedColors.pillBackground
                        ) {
                            Text(
                                text = "${mins}m",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else TextMutedSlate
                                ),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Category Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CATEGORY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        color = TextMutedSlate
                    )
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        val isSelected = category == cat
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { category = cat },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) ElectricIndigo else extendedColors.pillBackground
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else TextMutedSlate
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = TextMutedSlate)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            val date = blockDate
                            val newStartMillis = LocalDateTime.of(date, LocalTime.of(startHour, startMinute))
                                .atZone(zoneId)
                                .toInstant()
                                .toEpochMilli()
                            val newEndMillis = newStartMillis + durationMinutes * 60_000L

                            onSave(
                                timeBlock.copy(
                                    title = title.trim(),
                                    startTimestamp = newStartMillis,
                                    endTimestamp = newEndMillis,
                                    category = category
                                )
                            )
                            onDismiss()
                        }
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricIndigo),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Changes", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/**
 * Edit Habit Bottom Sheet: change title, frequency, or delete.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHabitSheet(
    habit: Habit,
    onDismiss: () -> Unit,
    onSave: (Habit) -> Unit,
    onDelete: (Habit) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = HabitLaneTheme.extendedColors

    var title by remember(habit) { mutableStateOf(habit.title) }
    var frequency by remember(habit) { mutableStateOf(habit.frequency) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extendedColors.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(TextMutedSlate.copy(alpha = 0.4f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .imePadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Edit Habit",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        letterSpacing = (-0.5).sp
                    ),
                    color = extendedColors.textPrimary
                )

                IconButton(
                    onClick = {
                        onDelete(habit)
                        onDismiss()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Habit",
                        tint = SoftCrimson
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Habit Title", color = TextMutedSlate) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extendedColors.pillBackground,
                    unfocusedContainerColor = extendedColors.pillBackground,
                    focusedBorderColor = ElectricIndigo,
                    unfocusedBorderColor = extendedColors.divider,
                    focusedTextColor = extendedColors.textPrimary,
                    unfocusedTextColor = extendedColors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("DAILY", "WEEKLY").forEach { freq ->
                    val isSelected = frequency == freq
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { frequency = freq },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) ElectricIndigo else extendedColors.pillBackground
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = freq,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else TextMutedSlate
                                )
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = TextMutedSlate)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onSave(habit.copy(title = title.trim(), frequency = frequency))
                            onDismiss()
                        }
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricIndigo),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Changes", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
