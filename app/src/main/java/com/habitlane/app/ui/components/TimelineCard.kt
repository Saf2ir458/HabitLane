package com.habitlane.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Work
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.data.local.entity.Habit
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TimeBlock
import com.habitlane.app.ui.theme.HabitLaneTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// ── Strict Monochromatic Architecture Colors ─────────────────────────────────
private val ObsidianBg = Color(0xFF090A0F)
private val SurfaceGraphite = Color(0xFF1A1D24)
private val HairlineDivider = Color(0x0AFFFFFF) // Color.White.copy(alpha = 0.04f)
private val BrandIndigo = Color(0xFF4F46E5)
private val SuccessEmerald = Color(0xFF10B981)
private val TextWhite = Color(0xFFF8FAFC)
private val TextSlate = Color(0xFF94A3B8)
private val TextMuted = Color(0xFF64748B)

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
 * Clean 20dp circular checkbox (Things 3 / Linear style).
 * Crisp emerald (#10B981) fill with white checkmark when completed.
 */
@Composable
fun GoogleTasksCheckbox(
    checked: Boolean,
    onCheckedChange: () -> Unit,
    modifier: Modifier = Modifier,
    checkedColor: Color = SuccessEmerald,
    uncheckedBorderColor: Color = TextMuted
) {
    val checkProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "svgCheckProgress"
    )

    val bgColor by animateColorAsState(
        targetValue = if (checked) checkedColor else Color.Transparent,
        animationSpec = tween(durationMillis = 180),
        label = "chkBgColor"
    )

    val borderColor by animateColorAsState(
        targetValue = if (checked) checkedColor else uncheckedBorderColor,
        animationSpec = tween(durationMillis = 180),
        label = "chkBorderColor"
    )

    Box(
        modifier = modifier
            .size(20.dp)
            .clip(CircleShape)
            .border(width = 1.5.dp, color = borderColor, shape = CircleShape)
            .background(bgColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 16.dp, color = checkedColor)
            ) { onCheckedChange() },
        contentAlignment = Alignment.Center
    ) {
        if (checkProgress > 0f) {
            Canvas(modifier = Modifier.size(11.dp)) {
                val w = size.width
                val h = size.height
                val strokeW = 1.6.dp.toPx()

                val p1 = Offset(0.18f * w, 0.50f * h)
                val p2 = Offset(0.42f * w, 0.74f * h)
                val p3 = Offset(0.82f * w, 0.26f * h)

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
 * Things 3 / Linear Style Borderless Task Row.
 * Sits directly on the obsidian canvas with 14dp vertical whitespace and ultra-fine hairline divider.
 */
@Composable
fun TaskTimelineCard(
    task: TaskItem,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val zoneId = ZoneId.systemDefault()
    val scheduledTimeString = task.scheduledTime?.let {
        Instant.ofEpochMilli(it).atZone(zoneId).format(timeFormatter)
    }

    val taskAlpha by animateFloatAsState(
        targetValue = if (task.isCompleted) 0.5f else 1f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "taskRowAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(taskAlpha)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = SuccessEmerald)
            ) { onToggle() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Left: Clean 20dp circular checkbox
                GoogleTasksCheckbox(
                    checked = task.isCompleted,
                    onCheckedChange = onToggle,
                    checkedColor = SuccessEmerald,
                    uncheckedBorderColor = TextMuted
                )

                Spacer(modifier = Modifier.width(14.dp))

                // Center: Task title in crisp bright #F8FAFC with subtle metadata underneath
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.Medium,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                        color = if (task.isCompleted) TextMuted else TextWhite,
                        fontSize = 15.sp,
                        lineHeight = 20.sp
                    )
                    val metadata = scheduledTimeString ?: task.notes?.takeIf { it.isNotBlank() }
                    if (metadata != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = metadata,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Right: Subtle, minimal duration pill in subdued graphite container
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = SurfaceGraphite
            ) {
                Text(
                    text = "${task.durationMinutes}m",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSlate,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }

        // Ultra-fine hairline divider
        HorizontalDivider(
            modifier = Modifier.padding(start = 54.dp, end = 20.dp),
            thickness = 0.5.dp,
            color = HairlineDivider
        )
    }
}

/**
 * Things 3 / Linear Style Borderless Time Block Row.
 * Features a clean 3.5dp vertical colored line on left and subdued time range.
 */
@Composable
fun FixedBlockTimelineCard(
    timeBlock: TimeBlock,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val zoneId = ZoneId.systemDefault()
    val startTime = Instant.ofEpochMilli(timeBlock.startTimestamp).atZone(zoneId).format(timeRangeFormatter)
    val endTime = Instant.ofEpochMilli(timeBlock.endTimestamp).atZone(zoneId).format(timeRangeFormatter)

    val blockColor = if (timeBlock.isLocalOnly) BrandIndigo else Color(0xFF38BDF8)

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
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Left: Clean 3.5dp vertical colored accent line
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .height(30.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(blockColor)
                )

                Spacer(modifier = Modifier.width(14.dp))

                // Center: Title and Time Range
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = timeBlock.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextWhite,
                        fontSize = 15.sp,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$startTime – $endTime",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSlate,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Right: Subtle category tag
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = SurfaceGraphite
            ) {
                Text(
                    text = if (timeBlock.isLocalOnly) timeBlock.category else "Google Cal",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSlate,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }

        // Ultra-fine hairline divider
        HorizontalDivider(
            modifier = Modifier.padding(start = 38.dp, end = 20.dp),
            thickness = 0.5.dp,
            color = HairlineDivider
        )
    }
}

/**
 * Things 3 / Linear Style Borderless Routine Row.
 * Shows sleek minimal step pill ("3/5 steps") and opens detail on click.
 */
@Composable
fun RoutineTimelineRow(
    routine: RoutineItemData,
    scheduledTimestamp: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val zoneId = ZoneId.systemDefault()
    val timeStr = Instant.ofEpochMilli(scheduledTimestamp).atZone(zoneId).format(timeRangeFormatter)

    val routineIcon = when (routine.iconType.lowercase()) {
        "morning" -> Icons.Default.WbSunny
        "night", "evening" -> Icons.Default.NightsStay
        "workout", "gym" -> Icons.Default.FitnessCenter
        "study" -> Icons.AutoMirrored.Filled.MenuBook
        else -> Icons.Default.Schedule
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = BrandIndigo)
            ) { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Left: Minimal routine icon inside rounded container
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(BrandIndigo.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = routineIcon,
                        contentDescription = null,
                        tint = BrandIndigo,
                        modifier = Modifier.size(15.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Center: Routine title and category
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = routine.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextWhite,
                        fontSize = 15.sp,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$timeStr • ${routine.category}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSlate,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Right: Sleek minimal step pill ("3/5 steps")
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = BrandIndigo.copy(alpha = 0.15f)
            ) {
                Text(
                    text = "${routine.completedSteps}/${routine.totalSteps} steps",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF818CF8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Ultra-fine hairline divider
        HorizontalDivider(
            modifier = Modifier.padding(start = 62.dp, end = 20.dp),
            thickness = 0.5.dp,
            color = HairlineDivider
        )
    }
}

/**
 * Things 3 / Linear Style Borderless Habit Row.
 */
@Composable
fun HabitTimelineRow(
    habit: Habit,
    isCompleted: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val habitAlpha by animateFloatAsState(
        targetValue = if (isCompleted) 0.5f else 1f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "habitRowAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(habitAlpha)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = SuccessEmerald)
            ) { onToggle() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Left: Clean 20dp circular checkbox
                GoogleTasksCheckbox(
                    checked = isCompleted,
                    onCheckedChange = onToggle,
                    checkedColor = SuccessEmerald,
                    uncheckedBorderColor = TextMuted
                )

                Spacer(modifier = Modifier.width(14.dp))

                // Center: Title and streak info
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habit.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isCompleted) FontWeight.Normal else FontWeight.Medium,
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else null,
                        color = if (isCompleted) TextMuted else TextWhite,
                        fontSize = 15.sp,
                        lineHeight = 20.sp
                    )
                    if (habit.streakCount > 0) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "🔥 ${habit.streakCount} day streak",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = SurfaceGraphite
            ) {
                Text(
                    text = "Habit",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSlate,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(start = 54.dp, end = 20.dp),
            thickness = 0.5.dp,
            color = HairlineDivider
        )
    }
}
