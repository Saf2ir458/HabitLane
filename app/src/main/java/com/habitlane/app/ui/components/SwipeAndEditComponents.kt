package com.habitlane.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.data.local.entity.Habit
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TimeBlock
import com.habitlane.app.ui.theme.AmberGold
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.ElectricIndigo
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.SoftCrimson
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.WarmSunsetOrange
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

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

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier.fillMaxWidth(),
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .graphicsLayer {
                        val isSwipingLeft = dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart
                        alpha = if (isSwipingLeft) {
                            (dismissState.progress * 3.2f).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                    }
                    .clip(RoundedCornerShape(24.dp))
                    .background(SoftCrimson)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete Item",
                    tint = Color.White,
                    modifier = Modifier
                        .size(21.dp)
                        .graphicsLayer {
                            val isSwipingLeft = dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart
                            val s = if (isSwipingLeft) {
                                (0.72f + dismissState.progress * 0.45f).coerceIn(0.72f, 1.15f)
                            } else {
                                0.72f
                            }
                            scaleX = s
                            scaleY = s
                        }
                )
            }
        },
        content = {
            content()
        }
    )
}

/**
 * Interactive Orange Block Duration Scrubber with "Snap 15 min" toggle
 * (Modeled directly after frames 00:04 - 00:07 of reference video `8c22b8a5192eb753d13e184372b00053_720374f2.mp4`).
 */
@Composable
fun InteractiveBlockDurationScrubber(
    title: String,
    startHour: Int,
    startMinute: Int,
    durationMinutes: Int,
    snapTo15Min: Boolean,
    onDurationChange: (Int) -> Unit,
    onSnapToggle: (Boolean) -> Unit
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val startTime = remember(startHour, startMinute) {
        LocalTime.of(startHour.coerceIn(0, 23), startMinute.coerceIn(0, 59))
    }
    val endTime = remember(startTime, durationMinutes) {
        startTime.plusMinutes(durationMinutes.toLong())
    }
    val fmt24 = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val stepMinutes = if (snapTo15Min) 15 else 5

    val formattedDuration = remember(durationMinutes) {
        val h = durationMinutes / 60
        val m = durationMinutes % 60
        if (h > 0) {
            String.format(Locale.getDefault(), "%dh %02dm", h, m)
        } else {
            "${m}m"
        }
    }

    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = extendedColors.pillBackground,
        border = BorderStroke(0.8.dp, extendedColors.divider),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${startTime.format(fmt24)} – ${endTime.format(fmt24)} · ${if (snapTo15Min) "snap to 15 min" else "5 min precision"}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = TextMutedSlate
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(extendedColors.surface)
                            .clickable {
                                val next = (durationMinutes - stepMinutes).coerceAtLeast(stepMinutes)
                                onDurationChange(next)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Decrease Duration",
                            tint = extendedColors.textPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(extendedColors.surface)
                            .clickable {
                                val next = (durationMinutes + stepMinutes).coerceAtMost(240)
                                onDurationChange(next)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Increase Duration",
                            tint = WarmSunsetOrange,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // Glowing Draggable Amber-Orange Block (Video 00:04 - 00:06)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .drawWithCache {
                        val blockBrush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF2B2E36),
                                WarmSunsetOrange
                            )
                        )
                        onDrawBehind {
                            drawRect(brush = blockBrush)
                            // Top pill handle inside the orange block (exact match to video)
                            val pillW = 46.dp.toPx()
                            val pillH = 4.dp.toPx()
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.78f),
                                topLeft = Offset((size.width - pillW) / 2f, 8.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(pillW, pillH),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(pillH / 2f, pillH / 2f)
                            )
                        }
                    }
                    .pointerInput(snapTo15Min, durationMinutes) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragAccumulator = 0f },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                dragAccumulator += dragAmount
                                val thresholdPx = 22f
                                if (kotlin.math.abs(dragAccumulator) >= thresholdPx) {
                                    val steps = (dragAccumulator / thresholdPx).toInt()
                                    dragAccumulator -= steps * thresholdPx
                                    val delta = steps * stepMinutes
                                    val updated = (durationMinutes + delta).coerceIn(stepMinutes, 240)
                                    val snapped = if (snapTo15Min) {
                                        ((updated + 7) / 15 * 15).coerceIn(15, 240)
                                    } else updated
                                    onDurationChange(snapped)
                                }
                            }
                        )
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = title.ifBlank { "Focused Block" },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = "${startTime.format(fmt24)}–${endTime.format(fmt24)} • Drag left/right to resize",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Bottom Row: Giant Duration Readout + "Snap 15 min" Switch (Video 00:05 - 00:06)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formattedDuration,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 23.sp,
                        letterSpacing = (-0.5).sp
                    ),
                    color = extendedColors.textPrimary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Switch(
                        checked = snapTo15Min,
                        onCheckedChange = { enabled ->
                            onSnapToggle(enabled)
                            if (enabled && durationMinutes % 15 != 0) {
                                onDurationChange(((durationMinutes + 7) / 15 * 15).coerceIn(15, 240))
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AmberGold,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = extendedColors.divider
                        )
                    )
                    Text(
                        text = "Snap 15 min",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        ),
                        color = extendedColors.textPrimary
                    )
                }
            }
        }
    }
}

/**
 * Edit Task Bottom Sheet: change title, scheduled time, interactive drag-to-resize duration, priority, notes,
 * start Focus Timer immediately, or delete.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskSheet(
    task: TaskItem,
    onDismiss: () -> Unit,
    onSave: (TaskItem) -> Unit,
    onDelete: (TaskItem) -> Unit,
    onStartFocus: ((TaskItem) -> Unit)? = null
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
    var snapTo15Min by remember { mutableStateOf(true) }
    var priority by remember(task) { mutableIntStateOf(task.priority) }
    var hasScheduledTime by remember(task) { mutableStateOf(task.scheduledTime != null) }
    var scheduledHour by remember(task) { mutableIntStateOf(existingDateTime?.hour ?: 9) }
    var scheduledMinute by remember(task) { mutableIntStateOf((existingDateTime?.minute ?: 0) / 15 * 15) }

    val timeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a") }
    val durationOptions = listOf(15, 30, 45, 60, 90, 120)
    val priorityOptions = listOf(1 to "Low", 2 to "Medium", 3 to "High")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extendedColors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(TextMutedSlate.copy(alpha = 0.4f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .imePadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.ifBlank { "Edit Task" },
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        letterSpacing = (-0.5).sp
                    ),
                    color = extendedColors.textPrimary,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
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

            // Video-Reference Interactive Drag-to-Resize Block Scrubber (00:04 - 00:07)
            InteractiveBlockDurationScrubber(
                title = title,
                startHour = scheduledHour,
                startMinute = scheduledMinute,
                durationMinutes = durationMinutes,
                snapTo15Min = snapTo15Min,
                onDurationChange = { durationMinutes = it },
                onSnapToggle = { snapTo15Min = it }
            )

            // Quick-Start Timer Button for this exact duration
            if (onStartFocus != null) {
                Button(
                    onClick = {
                        val targetDate = existingDateTime?.toLocalDate() ?: LocalDate.now()
                        val newScheduledMillis = if (hasScheduledTime) {
                            LocalDateTime.of(targetDate, LocalTime.of(scheduledHour, scheduledMinute))
                                .atZone(zoneId)
                                .toInstant()
                                .toEpochMilli()
                        } else null
                        val updatedTask = task.copy(
                            title = title.trim().ifBlank { task.title },
                            notes = notes.trim().ifBlank { null },
                            durationMinutes = durationMinutes,
                            priority = priority,
                            scheduledTime = newScheduledMillis
                        )
                        onSave(updatedTask)
                        onStartFocus(updatedTask)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarmSunsetOrange,
                        contentColor = Color(0xFF14171E)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Start ${durationMinutes} min Timer Now",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = Color(0xFF14171E)
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task Title", color = TextMutedSlate) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extendedColors.pillBackground,
                    unfocusedContainerColor = extendedColors.pillBackground,
                    focusedBorderColor = WarmSunsetOrange,
                    unfocusedBorderColor = extendedColors.divider,
                    focusedTextColor = extendedColors.textPrimary,
                    unfocusedTextColor = extendedColors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Category / Notes (optional)", color = TextMutedSlate) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extendedColors.pillBackground,
                    unfocusedContainerColor = extendedColors.pillBackground,
                    focusedBorderColor = WarmSunsetOrange,
                    unfocusedBorderColor = extendedColors.divider,
                    focusedTextColor = extendedColors.textPrimary,
                    unfocusedTextColor = extendedColors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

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
                            color = WarmSunsetOrange,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (hasScheduledTime) {
                    val previewTime = LocalTime.of(scheduledHour, scheduledMinute)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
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
                                    tint = WarmSunsetOrange,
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

            // Duration Quick Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(durationOptions) { mins ->
                    val isSelected = durationMinutes == mins
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { durationMinutes = mins },
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) WarmSunsetOrange else extendedColors.pillBackground
                    ) {
                        Text(
                            text = "${mins}m",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color(0xFF14171E) else TextMutedSlate
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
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
                                .clip(RoundedCornerShape(50))
                                .clickable { priority = prio },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) WarmSunsetOrange else extendedColors.pillBackground
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color(0xFF14171E) else TextMutedSlate
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Action Buttons (Matching "Done" dark pill in Video 00:05)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 28.dp),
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
                            val targetDate = existingDateTime?.toLocalDate() ?: LocalDate.now()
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE6E8EF)),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Done", color = Color(0xFF14171E), fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

/**
 * Edit Time Block Bottom Sheet: includes the Interactive Drag-to-Resize Orange Block Scrubber
 * with "Snap 15 min" toggle (Video 00:04 - 00:07).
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
    var startHour by remember(timeBlock) { mutableIntStateOf(startDateTime.hour) }
    var startMinute by remember(timeBlock) { mutableIntStateOf(startDateTime.minute / 15 * 15) }
    var durationMinutes by remember(timeBlock) { mutableIntStateOf(initialDuration) }
    var snapTo15Min by remember { mutableStateOf(true) }

    val timeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a") }
    val categories = listOf("Personal", "Study / Work", "Health / Fitness", "Leisure / Family")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extendedColors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(TextMutedSlate.copy(alpha = 0.4f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .imePadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.ifBlank { "Edit Time Block" },
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        letterSpacing = (-0.5).sp
                    ),
                    color = extendedColors.textPrimary,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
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

            // Video-Reference Interactive Drag-to-Resize Block Scrubber (00:04 - 00:07)
            InteractiveBlockDurationScrubber(
                title = title,
                startHour = startHour,
                startMinute = startMinute,
                durationMinutes = durationMinutes,
                snapTo15Min = snapTo15Min,
                onDurationChange = { durationMinutes = it },
                onSnapToggle = { snapTo15Min = it }
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Block Title", color = TextMutedSlate) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extendedColors.pillBackground,
                    unfocusedContainerColor = extendedColors.pillBackground,
                    focusedBorderColor = WarmSunsetOrange,
                    unfocusedBorderColor = extendedColors.divider,
                    focusedTextColor = extendedColors.textPrimary,
                    unfocusedTextColor = extendedColors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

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
                    shape = RoundedCornerShape(14.dp),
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
                                tint = WarmSunsetOrange,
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
                                .clip(RoundedCornerShape(50))
                                .clickable { category = cat },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) WarmSunsetOrange else extendedColors.pillBackground
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color(0xFF14171E) else TextMutedSlate
                                ),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 28.dp),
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
                            val date = startDateTime.toLocalDate()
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE6E8EF)),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Done", color = Color(0xFF14171E), fontWeight = FontWeight.ExtraBold)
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
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extendedColors.pillBackground,
                    unfocusedContainerColor = extendedColors.pillBackground,
                    focusedBorderColor = WarmSunsetOrange,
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
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { frequency = freq },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) WarmSunsetOrange else extendedColors.pillBackground
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = freq,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color(0xFF14171E) else TextMutedSlate
                                )
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 28.dp),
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE6E8EF)),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Save Changes", color = Color(0xFF14171E), fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
