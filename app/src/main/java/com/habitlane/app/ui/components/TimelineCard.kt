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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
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
private val cachedZoneId: ZoneId by lazy { ZoneId.systemDefault() }

/**
 * Flagship HabitLane Brand Logo Badge (Exact match to `image_166bcad9.png`:
 * pure vibrant orange squircle with the 3-piece white geometric ascending lanes & checkmark mark,
 * zero dark/purple surrounding frame).
 * Uses `drawWithCache` so Path and Brush objects are allocated zero times during scroll/animation.
 */
@Composable
fun HabitLaneLogoBadge(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height

                val orangeBgBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFF7724), Color(0xFFF45D08), Color(0xFFE04B00)),
                    start = Offset(w * 0.1f, h * 0.08f),
                    end = Offset(w * 0.9f, h * 0.92f)
                )

                // Helper to map 0..108 icon coordinates into 0..w, 0..h
                // Centered around the 22..86 mark area so it fills the squircle with balanced padding
                fun sx(x: Float): Float = ((x - 16f) / 76f) * w
                fun sy(y: Float): Float = ((y - 16f) / 76f) * h

                // Piece 1: Top-Left Ascending Slash with Flat Horizontal Top & Vertical Left Edge
                val piece1Shadow = Path().apply {
                    moveTo(sx(30.5f), sy(52.4f))
                    lineTo(sx(38.6f), sy(41.9f))
                    lineTo(sx(45.2f), sy(41.9f))
                    lineTo(sx(30.5f), sy(62.2f))
                    close()
                }
                val piece1 = Path().apply {
                    moveTo(sx(30.5f), sy(51.0f))
                    lineTo(sx(38.6f), sy(40.5f))
                    lineTo(sx(45.2f), sy(40.5f))
                    lineTo(sx(30.5f), sy(60.8f))
                    close()
                }

                // Piece 2: Middle Ascending Chevron Ribbon with Peak & Right Step
                val piece2Shadow = Path().apply {
                    moveTo(sx(30.5f), sy(65.6f))
                    lineTo(sx(50.8f), sy(36.9f))
                    lineTo(sx(58.8f), sy(47.4f))
                    lineTo(sx(54.5f), sy(53.2f))
                    lineTo(sx(50.8f), sy(48.2f))
                    lineTo(sx(30.5f), sy(76.2f))
                    close()
                }
                val piece2 = Path().apply {
                    moveTo(sx(30.5f), sy(64.2f))
                    lineTo(sx(50.8f), sy(35.5f))
                    lineTo(sx(58.8f), sy(46.0f))
                    lineTo(sx(54.5f), sy(51.8f))
                    lineTo(sx(50.8f), sy(46.8f))
                    lineTo(sx(30.5f), sy(74.8f))
                    close()
                }

                // Piece 3: Right Bold Checkmark Sweeping to Sharp Top-Right Tip
                val piece3Shadow = Path().apply {
                    moveTo(sx(46.2f), sy(58.6f))
                    lineTo(sx(50.5f), sy(52.9f))
                    lineTo(sx(54.8f), sy(58.6f))
                    lineTo(sx(77.5f), sy(30.6f))
                    lineTo(sx(77.5f), sy(43.6f))
                    lineTo(sx(54.8f), sy(69.9f))
                    close()
                }
                val piece3 = Path().apply {
                    moveTo(sx(46.2f), sy(57.2f))
                    lineTo(sx(50.5f), sy(51.5f))
                    lineTo(sx(54.8f), sy(57.2f))
                    lineTo(sx(77.5f), sy(29.2f))
                    lineTo(sx(77.5f), sy(42.2f))
                    lineTo(sx(54.8f), sy(68.5f))
                    close()
                }

                val shadowColor = Color(0x337A2200)

                onDrawBehind {
                    drawRect(brush = orangeBgBrush)
                    drawPath(path = piece1Shadow, color = shadowColor)
                    drawPath(path = piece2Shadow, color = shadowColor)
                    drawPath(path = piece3Shadow, color = shadowColor)
                    drawPath(path = piece1, color = Color.White)
                    drawPath(path = piece2, color = Color.White)
                    drawPath(path = piece3, color = Color.White)
                }
            }
    )
}

/**
 * Crisp Circular Animated Checkbox (Hardware-accelerated scale & cached stroke).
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
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "checkStrokeProgress"
    )

    val scale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.96f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "checkScale"
    )

    val bgColor by animateColorAsState(
        targetValue = if (checked) checkedColor else Color.White,
        animationSpec = tween(durationMillis = 140),
        label = "checkBgColor"
    )

    val borderColor by animateColorAsState(
        targetValue = if (checked) checkedColor else uncheckedBorderColor,
        animationSpec = tween(durationMillis = 140),
        label = "checkBorderColor"
    )

    Box(
        modifier = modifier
            .size(26.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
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
 * Clean White Task Card with Surgical Left Accent Bar & Semantic Priority Badge.
 * Optimized with `remember` for date formatting and `graphicsLayer` for zero-recomposition alpha.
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
    val scheduledTimeString = remember(task.scheduledTime) {
        task.scheduledTime?.let {
            Instant.ofEpochMilli(it).atZone(cachedZoneId).format(timeFormatter)
        }
    }
    val subtitleString = remember(task.durationMinutes, task.notes) {
        val cleanNotes = task.notes?.takeIf { it.isNotBlank() }
        if (cleanNotes != null) "${task.durationMinutes} mins • $cleanNotes" else "${task.durationMinutes} mins"
    }

    val rowAlpha by animateFloatAsState(
        targetValue = if (task.isCompleted) 0.58f else 1f,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "taskRowAlpha"
    )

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
            .graphicsLayer { alpha = rowAlpha }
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
                            text = subtitleString,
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
 * Clean White TimeBlock Card with Surgical Left Accent Bar.
 */
@Composable
fun FixedBlockTimelineCard(
    timeBlock: TimeBlock,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val timeRangeText = remember(timeBlock.startTimestamp, timeBlock.endTimestamp) {
        val startTime = Instant.ofEpochMilli(timeBlock.startTimestamp).atZone(cachedZoneId).format(timeRangeFormatter)
        val endTime = Instant.ofEpochMilli(timeBlock.endTimestamp).atZone(cachedZoneId).format(timeRangeFormatter)
        "$startTime – $endTime"
    }
    val durationMinutes = remember(timeBlock.startTimestamp, timeBlock.endTimestamp) {
        ((timeBlock.endTimestamp - timeBlock.startTimestamp) / 60_000L).coerceAtLeast(1L)
    }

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
                        text = timeRangeText,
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
 * Clean White Routine Row in Timeline with Deep Charcoal Play Action Button.
 */
@Composable
fun RoutineTimelineRow(
    routine: RoutineItemData,
    scheduledTimestamp: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val timeStr = remember(scheduledTimestamp) {
        Instant.ofEpochMilli(scheduledTimestamp).atZone(cachedZoneId).format(timeRangeFormatter)
    }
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
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "habitRowAlpha"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .graphicsLayer { alpha = habitAlpha }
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
