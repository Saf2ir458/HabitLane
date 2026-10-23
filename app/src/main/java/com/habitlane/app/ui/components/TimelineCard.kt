package com.habitlane.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.data.local.entity.Habit
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TimeBlock
import com.habitlane.app.ui.theme.CoralRose
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.RoyalBlueAccent
import com.habitlane.app.ui.theme.SoftButterPill
import com.habitlane.app.ui.theme.SoftButterText
import com.habitlane.app.ui.theme.SoftCoralPill
import com.habitlane.app.ui.theme.SoftCoralText
import com.habitlane.app.ui.theme.SoftLavenderPill
import com.habitlane.app.ui.theme.SoftMintPill
import com.habitlane.app.ui.theme.SoftMintText
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald
import com.habitlane.app.ui.theme.WarmSunsetOrange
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
 * Custom HabitLane Brand Logo Badge (Matches the new Adaptive Launcher Icon).
 */
@Composable
fun HabitLaneLogoBadge(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
    ) {
        val w = this.size.width
        val h = this.size.height

        // Warm Sunset Orange gradient base
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFF7A2F), Color(0xFFEA580C)),
                start = Offset.Zero,
                end = Offset(w, h)
            ),
            size = Size(w, h),
            cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
        )

        // Inner Deep Charcoal squircle
        val inset = w * 0.16f
        drawRoundRect(
            color = DeepInk,
            topLeft = Offset(inset, inset),
            size = Size(w - inset * 2f, h - inset * 2f),
            cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
        )

        // Secondary parallel momentum lane bar in Warm Orange
        val lanePath = Path().apply {
            moveTo(w * 0.34f, h * 0.40f)
            lineTo(w * 0.49f, h * 0.25f)
            lineTo(w * 0.55f, h * 0.31f)
            lineTo(w * 0.40f, h * 0.46f)
            close()
        }
        drawPath(path = lanePath, color = WarmSunsetOrange)

        // Primary white geometric lane + checkmark ribbon
        val checkPath = Path().apply {
            moveTo(w * 0.32f, h * 0.52f)
            lineTo(w * 0.38f, h * 0.46f)
            lineTo(w * 0.45f, h * 0.53f)
            lineTo(w * 0.63f, h * 0.35f)
            lineTo(w * 0.69f, h * 0.41f)
            lineTo(w * 0.45f, h * 0.65f)
            close()
        }
        drawPath(path = checkPath, color = Color.White)
    }
}

/**
 * Crisp Circular Animated Checkbox (Reference Image 1 & 3 style).
 */
@Composable
fun GoogleTasksCheckbox(
    checked: Boolean,
    onCheckedChange: () -> Unit,
    modifier: Modifier = Modifier,
    checkedColor: Color = VividEmerald,
    uncheckedBorderColor: Color = WarmSunsetOrange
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
        targetValue = if (checked) checkedColor else Color.White,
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
            .size(26.dp)
            .scale(scale)
            .clip(CircleShape)
            .border(width = 1.8.dp, color = borderColor, shape = CircleShape)
            .background(bgColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 20.dp, color = checkedColor),
                role = Role.Checkbox
            ) { onCheckedChange() },
        contentAlignment = Alignment.Center
    ) {
        if (checkProgress > 0f) {
            Canvas(modifier = Modifier.size(12.dp)) {
                val w = size.width
                val h = size.height
                val strokeW = 1.8.dp.toPx()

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
 * Compact Semantic Pill Badge.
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
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            ),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

/**
 * Clean White Task Card with Surgical Left Accent Bar & Semantic Priority Badge
 * (Matches Reference Image 2 & Image 3).
 */
@Composable
fun TaskTimelineCard(
    task: TaskItem,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    isTopThree: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val zoneId = ZoneId.systemDefault()
    val scheduledTimeString = task.scheduledTime?.let {
        Instant.ofEpochMilli(it).atZone(zoneId).format(timeFormatter)
    }

    val rowAlpha by animateFloatAsState(
        targetValue = if (task.isCompleted) 0.58f else 1f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "taskRowAlpha"
    )

    // Left 4dp vertical bar & semantic priority pill (Reference Image 2 & 3)
    val barColor = when {
        task.isCompleted -> VividEmerald
        isTopThree || task.priority == 2 -> WarmSunsetOrange
        task.priority >= 3 -> CoralRose
        else -> RoyalBlueAccent
    }

    val (badgeText, badgeBg, badgeFg) = when {
        task.isCompleted -> Triple("Completed", SoftMintPill, SoftMintText)
        isTopThree -> Triple("★ Top 3 Focus", SoftButterPill, SoftButterText)
        task.priority >= 3 -> Triple("● High Priority", SoftCoralPill, SoftCoralText)
        task.priority == 2 -> Triple("Medium", SoftButterPill, SoftButterText)
        else -> Triple("Low", SoftMintPill, SoftMintText)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .alpha(rowAlpha)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = WarmSunsetOrange)
            ) {
                if (onClick != null) onClick() else onToggle()
            },
        shape = RoundedCornerShape(20.dp),
        color = extendedColors.surface,
        border = BorderStroke(0.8.dp, extendedColors.divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Left: 4.5dp Vertical Accent Bar (Reference Image 3 style)
                Box(
                    modifier = Modifier
                        .width(4.5.dp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(50))
                        .background(barColor)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactMetadataPill(
                            text = badgeText,
                            containerColor = badgeBg,
                            contentColor = badgeFg
                        )
                        if (scheduledTimeString != null) {
                            Text(
                                text = scheduledTimeString,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    color = TextMutedSlate
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                        color = if (task.isCompleted) TextMutedSlate else extendedColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = TextMutedSlate,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = buildList {
                                add("${task.durationMinutes} mins")
                                task.notes?.takeIf { it.isNotBlank() }?.let { add(it) }
                            }.joinToString(" • "),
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

            GoogleTasksCheckbox(
                checked = task.isCompleted,
                onCheckedChange = onToggle,
                checkedColor = VividEmerald,
                uncheckedBorderColor = barColor
            )
        }
    }
}

/**
 * Clean White TimeBlock Card with Surgical Left Accent Bar (Reference Image 3 Timeline Card style).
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

    val isExternalCal = !timeBlock.isLocalOnly
    val barColor = if (isExternalCal) RoyalBlueAccent else WarmSunsetOrange
    val pillBg = if (isExternalCal) SoftLavenderPill else SoftButterPill
    val pillFg = if (isExternalCal) RoyalBlueAccent else SoftButterText

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(20.dp))
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = barColor)
                    ) { onClick() }
                } else Modifier
            ),
        shape = RoundedCornerShape(20.dp),
        color = extendedColors.surface,
        border = BorderStroke(0.8.dp, extendedColors.divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.5.dp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(50))
                        .background(barColor)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = timeBlock.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            color = barColor
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = timeBlock.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold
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

            CompactMetadataPill(
                text = if (isExternalCal) "Cal • ${durationMinutes}m" else "${durationMinutes}m",
                containerColor = pillBg,
                contentColor = pillFg
            )
        }
    }
}

/**
 * Clean White Routine Row in Timeline with Deep Charcoal Play Action Button (Reference Image 1 Tasks style).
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
    val isCompleted = routine.totalSteps > 0 && routine.completedSteps >= routine.totalSteps
    val barColor = if (isCompleted) VividEmerald else WarmSunsetOrange

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = WarmSunsetOrange)
            ) { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = extendedColors.surface,
        border = BorderStroke(0.8.dp, extendedColors.divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.5.dp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(50))
                        .background(barColor)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = routine.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            color = barColor
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = routine.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = extendedColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$timeStr • ${routine.completedSteps}/${routine.totalSteps} steps • ${routine.durationText}",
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

            // Deep Charcoal Circular Action Button (Reference Image 1 Tasks list style)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isCompleted) SoftMintPill else DeepInk),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open Routine",
                    tint = if (isCompleted) SoftMintText else Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Clean White Habit Card in Timeline with Emerald Accent Bar.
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
        targetValue = if (isCompleted) 0.58f else 1f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "habitRowAlpha"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .alpha(habitAlpha)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = VividEmerald)
            ) {
                if (onClick != null) onClick() else onToggle()
            },
        shape = RoundedCornerShape(20.dp),
        color = extendedColors.surface,
        border = BorderStroke(0.8.dp, extendedColors.divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.5.dp)
                        .height(38.dp)
                        .clip(RoundedCornerShape(50))
                        .background(VividEmerald)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habit.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else null,
                        color = if (isCompleted) TextMutedSlate else extendedColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (habit.streakCount > 0) "🔥 ${habit.streakCount} day streak • Daily habit" else "Daily habit • 15 mins",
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

            GoogleTasksCheckbox(
                checked = isCompleted,
                onCheckedChange = onToggle,
                checkedColor = VividEmerald,
                uncheckedBorderColor = VividEmerald
            )
        }
    }
}
