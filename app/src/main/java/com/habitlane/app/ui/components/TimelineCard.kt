package com.habitlane.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.data.local.entity.Habit
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TimeBlock
import com.habitlane.app.ui.theme.CleanCyan
import com.habitlane.app.ui.theme.ElectricIndigo
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Immutable
sealed interface TimelineEntry {
    data class BlockEntry(val timeBlock: TimeBlock) : TimelineEntry
    data class TaskEntry(val task: TaskItem) : TimelineEntry
    data class RoutineEntry(val routine: RoutineItemData, val scheduledTimestamp: Long) : TimelineEntry
    data class HabitEntry(val habit: Habit, val isCompleted: Boolean, val scheduledTimestamp: Long) : TimelineEntry

    val timestamp: Long
        get() = when (this) {
            is BlockEntry -> timeBlock.startTimestamp
            is TaskEntry -> task.scheduledTime ?: 0L
            is RoutineEntry -> scheduledTimestamp
            is HabitEntry -> scheduledTimestamp
        }
}

private val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a")
private val timeRangeFormatter = DateTimeFormatter.ofPattern("hh:mm a")

/**
 * 20dp Circular Animated Checkbox (Linear / Things 3 precision).
 * Reserved exclusively for Vivid Emerald (#10B981) fill with crisp vector checkmark when completed.
 */
@Composable
fun GoogleTasksCheckbox(
    checked: Boolean,
    onCheckedChange: () -> Unit,
    modifier: Modifier = Modifier,
    checkedColor: Color = VividEmerald,
    uncheckedBorderColor: Color = TextMutedSlate.copy(alpha = 0.55f)
) {
    val checkProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "checkStrokeProgress"
    )

    val scale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.96f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "checkScale"
    )

    val bgColor by animateColorAsState(
        targetValue = if (checked) checkedColor else Color.Transparent,
        animationSpec = tween(durationMillis = 160),
        label = "checkBgColor"
    )

    val borderColor by animateColorAsState(
        targetValue = if (checked) checkedColor else uncheckedBorderColor,
        animationSpec = tween(durationMillis = 160),
        label = "checkBorderColor"
    )

    Box(
        modifier = modifier
            .size(20.dp)
            .scale(scale)
            .clip(CircleShape)
            .border(width = 1.5.dp, color = borderColor, shape = CircleShape)
            .background(bgColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 18.dp, color = checkedColor),
                role = Role.Checkbox
            ) { onCheckedChange() },
        contentAlignment = Alignment.Center
    ) {
        if (checkProgress > 0f) {
            Canvas(modifier = Modifier.size(11.dp)) {
                val w = size.width
                val h = size.height
                val strokeW = 1.65.dp.toPx()

                val p1 = Offset(0.18f * w, 0.52f * h)
                val p2 = Offset(0.42f * w, 0.76f * h)
                val p3 = Offset(0.84f * w, 0.26f * h)

                if (checkProgress <= 0.4f) {
                    val frac = checkProgress / 0.4f
                    val currentPoint = Offset(
                        p1.x + (p2.x - p1.x) * frac,
                        p1.y + (p2.y - p1.y) * frac
                    )
                    drawLine(
                        color = Color.White,
                        start = p1,
                        end = currentPoint,
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                } else {
                    drawLine(
                        color = Color.White,
                        start = p1,
                        end = p2,
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                    val frac = (checkProgress - 0.4f) / 0.6f
                    val currentPoint = Offset(
                        p2.x + (p3.x - p2.x) * frac,
                        p2.y + (p3.y - p2.y) * frac
                    )
                    drawLine(
                        color = Color.White,
                        start = p2,
                        end = currentPoint,
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

/**
 * Compact Right-Aligned Metadata / Duration Pill.
 */
@Composable
fun CompactMetadataPill(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = HabitLaneTheme.extendedColors.pillBackground,
    contentColor: Color = TextMutedSlate
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = contentColor
            ),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

/**
 * Borderless Task Row sitting directly on the canvas (Kills "Card Soup").
 * - 12dp vertical padding
 * - 20dp circular animated checkbox on the left (toggles completion)
 * - Tapping the body opens Edit Task Bottom Sheet ([onClick])
 * - 15sp SemiBold item title + 12sp #94A3B8 metadata
 * - Compact duration pill on the right
 * - 0.5dp hairline divider
 */
@Composable
fun TaskTimelineCard(
    task: TaskItem,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val zoneId = ZoneId.systemDefault()
    val scheduledTimeString = task.scheduledTime?.let {
        Instant.ofEpochMilli(it).atZone(zoneId).format(timeFormatter)
    }

    val rowAlpha by animateFloatAsState(
        targetValue = if (task.isCompleted) 0.48f else 1f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "taskRowAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = ElectricIndigo)
            ) {
                if (onClick != null) onClick() else onToggle()
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Left: 20dp circular animated checkbox
                GoogleTasksCheckbox(
                    checked = task.isCompleted,
                    onCheckedChange = onToggle,
                    checkedColor = VividEmerald,
                    uncheckedBorderColor = TextMutedSlate.copy(alpha = 0.55f)
                )

                Spacer(modifier = Modifier.width(14.dp))

                // Center: 15sp SemiBold item title + 12sp #94A3B8 metadata
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                        color = if (task.isCompleted) TextMutedSlate else extendedColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val metadata = scheduledTimeString ?: task.notes?.takeIf { it.isNotBlank() }
                    if (metadata != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = metadata,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                color = TextMutedSlate
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Right: Compact duration pill
            CompactMetadataPill(
                text = "${task.durationMinutes}m",
                containerColor = extendedColors.pillBackground,
                contentColor = TextMutedSlate
            )
        }

        // 0.5dp Hairline Divider aligned with text start
        HorizontalDivider(
            modifier = Modifier.padding(start = 54.dp, end = 20.dp),
            thickness = 0.5.dp,
            color = extendedColors.divider
        )
    }
}

/**
 * Borderless Time Block Row sitting directly on the canvas.
 * - 12dp vertical padding
 * - Surgical 3dp vertical accent bar on the left
 * - 15sp SemiBold title + 12sp #94A3B8 time range metadata
 * - Compact duration / category pill on the right
 * - 0.5dp hairline divider
 */
@Composable
fun FixedBlockTimelineCard(
    timeBlock: TimeBlock,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val zoneId = ZoneId.systemDefault()
    val startTime = Instant.ofEpochMilli(timeBlock.startTimestamp).atZone(zoneId).format(timeRangeFormatter)
    val endTime = Instant.ofEpochMilli(timeBlock.endTimestamp).atZone(zoneId).format(timeRangeFormatter)
    val durationMinutes = ((timeBlock.endTimestamp - timeBlock.startTimestamp) / 60_000L).coerceAtLeast(1L)

    val blockColor = if (timeBlock.isLocalOnly) ElectricIndigo else CleanCyan

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = blockColor)
                    ) { onClick() }
                } else Modifier
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Left: 20dp aligned container with 3dp vertical surgical accent bar
                Box(
                    modifier = Modifier.size(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(20.dp)
                            .clip(RoundedCornerShape(1.5.dp))
                            .background(blockColor)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Center: 15sp SemiBold title and 12sp muted slate time range
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = timeBlock.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = extendedColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$startTime – $endTime",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            color = TextMutedSlate
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Right: Compact duration pill
            CompactMetadataPill(
                text = "${durationMinutes}m",
                containerColor = extendedColors.pillBackground,
                contentColor = TextMutedSlate
            )
        }

        // 0.5dp Hairline Divider
        HorizontalDivider(
            modifier = Modifier.padding(start = 54.dp, end = 20.dp),
            thickness = 0.5.dp,
            color = extendedColors.divider
        )
    }
}

/**
 * Borderless Routine Row sitting directly on the canvas.
 */
@Composable
fun RoutineTimelineRow(
    routine: RoutineItemData,
    scheduledTimestamp: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val zoneId = ZoneId.systemDefault()
    val timeStr = Instant.ofEpochMilli(scheduledTimestamp).atZone(zoneId).format(timeRangeFormatter)

    val routineIcon = when (routine.iconType.lowercase()) {
        "morning" -> Icons.Default.WbSunny
        "night", "evening" -> Icons.Default.NightsStay
        "workout", "gym" -> Icons.Default.FitnessCenter
        "study" -> Icons.AutoMirrored.Filled.MenuBook
        else -> Icons.Default.Schedule
    }

    val isCompleted = routine.totalSteps > 0 && routine.completedSteps >= routine.totalSteps

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = ElectricIndigo)
            ) { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(
                            if (isCompleted) VividEmerald.copy(alpha = 0.16f)
                            else ElectricIndigo.copy(alpha = 0.14f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = routineIcon,
                        contentDescription = null,
                        tint = if (isCompleted) VividEmerald else ElectricIndigo,
                        modifier = Modifier.size(12.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = routine.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = extendedColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$timeStr • ${routine.category}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            color = TextMutedSlate
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            CompactMetadataPill(
                text = routine.durationText.ifBlank { "${routine.completedSteps}/${routine.totalSteps}" },
                containerColor = if (isCompleted) VividEmerald.copy(alpha = 0.14f) else extendedColors.pillBackground,
                contentColor = if (isCompleted) VividEmerald else TextMutedSlate
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(start = 54.dp, end = 20.dp),
            thickness = 0.5.dp,
            color = extendedColors.divider
        )
    }
}

/**
 * Borderless Habit Row sitting directly on the canvas.
 */
@Composable
fun HabitTimelineRow(
    habit: Habit,
    isCompleted: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val habitAlpha by animateFloatAsState(
        targetValue = if (isCompleted) 0.48f else 1f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "habitRowAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(habitAlpha)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = ElectricIndigo)
            ) {
                if (onClick != null) onClick() else onToggle()
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                GoogleTasksCheckbox(
                    checked = isCompleted,
                    onCheckedChange = onToggle,
                    checkedColor = VividEmerald,
                    uncheckedBorderColor = TextMutedSlate.copy(alpha = 0.55f)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habit.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else null,
                        color = if (isCompleted) TextMutedSlate else extendedColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (habit.streakCount > 0) "${habit.streakCount}d streak" else "Daily habit",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            color = TextMutedSlate
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            CompactMetadataPill(
                text = "15m",
                containerColor = extendedColors.pillBackground,
                contentColor = TextMutedSlate
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(start = 54.dp, end = 20.dp),
            thickness = 0.5.dp,
            color = extendedColors.divider
        )
    }
}
