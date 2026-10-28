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
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.habitlane.app.ui.theme.AccentAmber
import com.habitlane.app.ui.theme.AccentMint
import com.habitlane.app.ui.theme.DeepCharcoalInk
import com.habitlane.app.ui.theme.SlateBorder
import com.habitlane.app.ui.theme.SlateBorderStrong
import com.habitlane.app.ui.theme.SlateCard
import com.habitlane.app.ui.theme.SlateCardCompleted
import com.habitlane.app.ui.theme.SlateCardFeatured
import com.habitlane.app.ui.theme.SlatePill
import com.habitlane.app.ui.theme.SoftButterPill
import com.habitlane.app.ui.theme.SoftButterText
import com.habitlane.app.ui.theme.SoftMintPill
import com.habitlane.app.ui.theme.SoftMintText
import com.habitlane.app.ui.theme.SoftOffWhite
import com.habitlane.app.ui.theme.SoftWhitePill
import com.habitlane.app.ui.theme.TextMutedSlate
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
 * Flagship HabitLane Brand Logo Badge (Layered Charcoal Squircle with
 * 4-Fold Interlocking Off-White, Silver & Cool-Slate Quatrefoil Ribbons and Central
 * 4-Pointed Concave Star).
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
                val cx = w * 0.5f
                val cy = h * 0.5f
                val cr = cornerRadius.toPx()

                val darkBgBrush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF2A2E39),
                        Color(0xFF1D2028),
                        Color(0xFF14171D)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )

                val logoOffWhite = Color(0xFFECEDF2)
                val topGlowBrush = Brush.verticalGradient(
                    colors = listOf(logoOffWhite.copy(alpha = 0.08f), Color.Transparent),
                    startY = 0f,
                    endY = h * 0.42f
                )

                val rimBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4C5365),
                        Color(0xFF2E3340),
                        Color(0xFF1B1E26)
                    ),
                    startY = 0f,
                    endY = h
                )

                fun sx(x: Float): Float = ((x - 16f) / 76f) * w
                fun sy(y: Float): Float = ((y - 16f) / 76f) * h

                val starR = w * 0.145f
                val starCurve = w * 0.022f
                val centerStarPath = Path().apply {
                    moveTo(cx, cy - starR)
                    quadraticTo(cx + starCurve, cy - starCurve, cx + starR, cy)
                    quadraticTo(cx + starCurve, cy + starCurve, cx, cy + starR)
                    quadraticTo(cx - starCurve, cy + starCurve, cx - starR, cy)
                    quadraticTo(cx - starCurve, cy - starCurve, cx, cy - starR)
                    close()
                }

                val outerStarR = w * 0.255f
                val outerStarCurve = w * 0.095f
                val whiteInnerFramePath = Path().apply {
                    moveTo(cx, cy - outerStarR)
                    quadraticTo(cx + outerStarCurve, cy - outerStarCurve, cx + outerStarR, cy)
                    quadraticTo(cx + outerStarCurve, cy + outerStarCurve, cx, cy + outerStarR)
                    quadraticTo(cx - outerStarCurve, cy + outerStarCurve, cx - outerStarR, cy)
                    quadraticTo(cx - outerStarCurve, cy - outerStarCurve, cx, cy - outerStarR)
                    close()
                }

                val mediumGreyColor = Color(0xFF9BA1B0)
                val lightSilverColor = Color(0xFFD9DCE6)
                val darkCutoutColor = Color(0xFF181B22)

                val diagOffset = w * 0.145f
                val diagPetalRadius = w * 0.155f

                val cardOffset = w * 0.185f
                val cardOuterRadius = w * 0.165f
                val cardInnerCutRadius = w * 0.118f

                val ribbonStroke = Stroke(width = w * 0.068f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                val darkGapStroke = Stroke(width = w * 0.024f, cap = StrokeCap.Round)

                val topRibbon = Path().apply {
                    moveTo(sx(39f), sy(43f))
                    cubicTo(sx(39f), sy(23f), sx(69f), sy(23f), sx(69f), sy(43f))
                    quadraticTo(sx(69f), sy(51f), sx(58f), sy(54f))
                }
                val rightRibbon = Path().apply {
                    moveTo(sx(65f), sy(39f))
                    cubicTo(sx(85f), sy(39f), sx(85f), sy(69f), sx(65f), sy(69f))
                    quadraticTo(sx(57f), sy(69f), sx(54f), sy(58f))
                }
                val bottomRibbon = Path().apply {
                    moveTo(sx(69f), sy(65f))
                    cubicTo(sx(69f), sy(85f), sx(39f), sy(85f), sx(39f), sy(65f))
                    quadraticTo(sx(39f), sy(57f), sx(50f), sy(54f))
                }
                val leftRibbon = Path().apply {
                    moveTo(sx(43f), sy(69f))
                    cubicTo(sx(23f), sy(69f), sx(23f), sy(39f), sx(43f), sy(39f))
                    quadraticTo(sx(51f), sy(39f), sx(54f), sy(50f))
                }

                onDrawBehind {
                    drawRect(brush = darkBgBrush)
                    drawRect(brush = topGlowBrush)

                    drawCircle(
                        color = mediumGreyColor,
                        radius = diagPetalRadius,
                        center = Offset(cx - diagOffset, cy - diagOffset)
                    )
                    drawCircle(
                        color = mediumGreyColor,
                        radius = diagPetalRadius,
                        center = Offset(cx + diagOffset, cy - diagOffset)
                    )
                    drawCircle(
                        color = mediumGreyColor,
                        radius = diagPetalRadius,
                        center = Offset(cx + diagOffset, cy + diagOffset)
                    )
                    drawCircle(
                        color = mediumGreyColor,
                        radius = diagPetalRadius,
                        center = Offset(cx - diagOffset, cy + diagOffset)
                    )

                    val cardinalCenters = listOf(
                        Offset(cx, cy - cardOffset),
                        Offset(cx + cardOffset, cy),
                        Offset(cx, cy + cardOffset),
                        Offset(cx - cardOffset, cy)
                    )
                    cardinalCenters.forEach { c ->
                        drawCircle(color = lightSilverColor, radius = cardOuterRadius, center = c)
                    }
                    cardinalCenters.forEach { c ->
                        drawCircle(color = darkCutoutColor, radius = cardInnerCutRadius, center = c)
                    }

                    drawPath(path = topRibbon, color = logoOffWhite, style = ribbonStroke)
                    drawPath(path = rightRibbon, color = logoOffWhite, style = ribbonStroke)
                    drawPath(path = bottomRibbon, color = logoOffWhite, style = ribbonStroke)
                    drawPath(path = leftRibbon, color = logoOffWhite, style = ribbonStroke)

                    drawPath(path = whiteInnerFramePath, color = logoOffWhite)
                    drawPath(path = centerStarPath, color = darkCutoutColor)

                    drawLine(
                        color = darkCutoutColor,
                        start = Offset(cx - starR * 0.85f, cy - starR * 0.85f),
                        end = Offset(cx - outerStarR * 0.95f, cy - outerStarR * 0.45f),
                        strokeWidth = darkGapStroke.width,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = darkCutoutColor,
                        start = Offset(cx + starR * 0.85f, cy - starR * 0.85f),
                        end = Offset(cx + outerStarR * 0.45f, cy - outerStarR * 0.95f),
                        strokeWidth = darkGapStroke.width,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = darkCutoutColor,
                        start = Offset(cx + starR * 0.85f, cy + starR * 0.85f),
                        end = Offset(cx + outerStarR * 0.95f, cy + outerStarR * 0.45f),
                        strokeWidth = darkGapStroke.width,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = darkCutoutColor,
                        start = Offset(cx - starR * 0.85f, cy + starR * 0.85f),
                        end = Offset(cx - outerStarR * 0.45f, cy + outerStarR * 0.95f),
                        strokeWidth = darkGapStroke.width,
                        cap = StrokeCap.Round
                    )

                    drawRoundRect(
                        brush = rimBrush,
                        cornerRadius = CornerRadius(cr, cr),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
            }
    )
}

/**
 * Crisp Circular Animated Checkbox with a Soft Sage-Mint (`#34A874`) active fill,
 * bouncy spring scale pop, and crisp white checkmark stroke.
 */
@Composable
fun GoogleTasksCheckbox(
    checked: Boolean,
    onCheckedChange: () -> Unit,
    modifier: Modifier = Modifier,
    checkedColor: Color = AccentMint,
    uncheckedBorderColor: Color = Color(0xFFC8CEDB)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val effectiveCheckedColor = if (checkedColor == SoftOffWhite) AccentMint else checkedColor
    val effectiveUncheckedBorder = if (uncheckedBorderColor == SoftOffWhite) Color(0xFFC8CEDB) else uncheckedBorderColor

    val checkProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing),
        label = "checkStrokeProgress"
    )

    val checkScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "checkScale"
    )

    val bgColor by animateColorAsState(
        targetValue = if (checked) effectiveCheckedColor else Color(0xFFF5F7FA),
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "checkBgColor"
    )

    val borderColor by animateColorAsState(
        targetValue = if (checked) effectiveCheckedColor else effectiveUncheckedBorder,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "checkBorderColor"
    )

    Box(
        modifier = modifier
            .size(25.dp)
            .springPressScale(interactionSource = interactionSource, pressedScale = 0.85f)
            .graphicsLayer {
                scaleX = checkScale
                scaleY = checkScale
            }
            .clip(CircleShape)
            .border(width = 1.6.dp, color = borderColor, shape = CircleShape)
            .background(bgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 20.dp, color = effectiveCheckedColor),
                role = Role.Checkbox
            ) { onCheckedChange() },
        contentAlignment = Alignment.Center
    ) {
        if (checkProgress > 0f) {
            Canvas(modifier = Modifier.size(12.dp)) {
                val w = size.width
                val h = size.height
                val strokeW = 2.0.dp.toPx()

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
 * Bordered Editorial Pill Tag in Softened Light Mode with optional subtle accent dot.
 */
@Composable
fun CompactMetadataPill(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = SlatePill,
    contentColor: Color = SoftOffWhite,
    borderColor: Color = SlateBorder,
    dotColor: Color? = null
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(5.5.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = contentColor,
                    letterSpacing = (-0.1).sp
                )
            )
        }
    }
}

/**
 * Editorial Multi-Tier Task Card in Softened Light Mode:
 * - Crisp white surface with subtle border and tactile spring press-scale
 * - Top row: Bordered category & duration pills with subtle Amber/Mint status dot + formatted time
 * - Middle row: Softened charcoal 16.5.sp editorial title + muted slate subtitle
 * - Bottom row: Sage-Mint spring checkbox status on the left + tactile Focus pill on the right
 */
@Composable
fun TaskTimelineCard(
    task: TaskItem,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    isTopThree: Boolean = false,
    onClick: (() -> Unit)? = null,
    onStartFocus: (() -> Unit)? = null
) {
    val cardInteractionSource = remember { MutableInteractionSource() }
    val focusBtnInteractionSource = remember { MutableInteractionSource() }

    val scheduledTimeString = remember(task.scheduledTime) {
        task.scheduledTime?.let {
            Instant.ofEpochMilli(it).atZone(cachedZoneId).format(timeFormatter)
        }
    }
    val cleanNotes = remember(task.notes) {
        task.notes?.takeIf { it.isNotBlank() }
    }

    val rowAlpha by animateFloatAsState(
        targetValue = if (task.isCompleted) 0.68f else 1f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "taskRowAlpha"
    )
    val completionScale by animateFloatAsState(
        targetValue = if (task.isCompleted) 0.99f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "taskCompletionScale"
    )

    val targetCardBgColor = when {
        task.isCompleted -> SlateCardCompleted
        isTopThree -> SlateCardFeatured
        else -> SlateCard
    }
    val cardBgColor by animateColorAsState(
        targetValue = targetCardBgColor,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "taskCardBgColor"
    )

    val targetBorderColor = when {
        isTopThree && !task.isCompleted -> SlateBorderStrong
        else -> SlateBorder
    }
    val cardBorderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "taskCardBorderColor"
    )

    val priorityTagText = when {
        task.isCompleted -> "Completed"
        isTopThree -> "Top 3 Priority"
        task.priority >= 3 -> "High Priority"
        task.priority == 2 -> "Focus Task"
        else -> "Quick Task"
    }

    val priorityPillBg = when {
        task.isCompleted -> SoftMintPill
        isTopThree || task.priority >= 3 -> SoftButterPill
        else -> SlatePill
    }
    val priorityPillText = when {
        task.isCompleted -> SoftMintText
        isTopThree || task.priority >= 3 -> SoftButterText
        else -> SoftOffWhite
    }
    val priorityPillBorder = when {
        task.isCompleted -> AccentMint.copy(alpha = 0.28f)
        isTopThree || task.priority >= 3 -> AccentAmber.copy(alpha = 0.30f)
        else -> SlateBorder
    }
    val priorityDotColor = when {
        task.isCompleted -> AccentMint
        isTopThree || task.priority >= 3 -> AccentAmber
        else -> null
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .springPressScale(interactionSource = cardInteractionSource, pressedScale = 0.975f)
            .graphicsLayer {
                alpha = rowAlpha
                scaleX = completionScale
                scaleY = completionScale
            }
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = cardInteractionSource,
                indication = ripple(color = SoftOffWhite)
            ) {
                if (onClick != null) onClick() else onToggle()
            },
        shape = RoundedCornerShape(24.dp),
        color = cardBgColor,
        border = BorderStroke(1.dp, cardBorderColor),
        shadowElevation = if (task.isCompleted) 0.dp else 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Top Row: Bordered Pill Tags on Left | Timestamp on Right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactMetadataPill(
                        text = priorityTagText,
                        containerColor = priorityPillBg,
                        contentColor = priorityPillText,
                        borderColor = priorityPillBorder,
                        dotColor = priorityDotColor
                    )
                    CompactMetadataPill(
                        text = "${task.durationMinutes} min",
                        containerColor = Color.Transparent,
                        contentColor = TextMutedSlate,
                        borderColor = SlateBorder
                    )
                }

                Text(
                    text = scheduledTimeString ?: "${task.durationMinutes}m slot",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMutedSlate
                    )
                )
            }

            // 2. Middle Row: Softened Charcoal Editorial Task Title + Optional Notes
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.5.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.25).sp
                    ),
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                    color = if (task.isCompleted) TextMutedSlate else SoftOffWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = cleanNotes ?: if (scheduledTimeString != null) {
                        "Scheduled for $scheduledTimeString • +25 XP on completion"
                    } else {
                        "Ready for deep focus • +25 XP on completion"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextMutedSlate
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 3. Bottom Row: Checkbox + Status on Left | Tactile Focus Action Button on Right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onToggle() }
                ) {
                    GoogleTasksCheckbox(
                        checked = task.isCompleted,
                        onCheckedChange = onToggle,
                        checkedColor = AccentMint,
                        uncheckedBorderColor = Color(0xFFC8CEDB)
                    )
                    Text(
                        text = if (task.isCompleted) "Completed" else "Mark Complete",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        ),
                        color = if (task.isCompleted) SoftMintText else SoftOffWhite
                    )
                }

                if (!task.isCompleted && onStartFocus != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SoftWhitePill,
                        modifier = Modifier
                            .springPressScale(interactionSource = focusBtnInteractionSource, pressedScale = 0.92f)
                            .clip(RoundedCornerShape(50))
                            .clickable(
                                interactionSource = focusBtnInteractionSource,
                                indication = ripple(color = Color.White)
                            ) { onStartFocus() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Start ${task.durationMinutes}m Timer",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Focus",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Softened Light-Mode TimeBlock Card with Top Pill Tag, Softened Charcoal Title, and Clock Time Range Row.
 */
@Composable
fun FixedBlockTimelineCard(
    timeBlock: TimeBlock,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val timeRangeText = remember(timeBlock.startTimestamp, timeBlock.endTimestamp) {
        val startTime = Instant.ofEpochMilli(timeBlock.startTimestamp).atZone(cachedZoneId).format(timeRangeFormatter)
        val endTime = Instant.ofEpochMilli(timeBlock.endTimestamp).atZone(cachedZoneId).format(timeRangeFormatter)
        "$startTime - $endTime"
    }
    val durationMinutes = remember(timeBlock.startTimestamp, timeBlock.endTimestamp) {
        ((timeBlock.endTimestamp - timeBlock.startTimestamp) / 60_000L).coerceAtLeast(1L)
    }

    val isExternalCal = !timeBlock.isLocalOnly

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .then(
                if (onClick != null) {
                    Modifier.springPressScale(interactionSource = interactionSource, pressedScale = 0.975f)
                } else Modifier
            )
            .clip(RoundedCornerShape(24.dp))
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = SoftOffWhite)
                    ) { onClick() }
                } else Modifier
            ),
        shape = RoundedCornerShape(24.dp),
        color = if (isExternalCal) Color(0xFFF8FAFE) else SlateCard,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CompactMetadataPill(
                        text = timeBlock.category.ifBlank { "Time Block" },
                        containerColor = SlatePill,
                        contentColor = SoftOffWhite,
                        borderColor = SlateBorder,
                        dotColor = AccentMint
                    )
                    CompactMetadataPill(
                        text = "${durationMinutes}m",
                        containerColor = Color.Transparent,
                        contentColor = TextMutedSlate,
                        borderColor = SlateBorder
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = TextMutedSlate,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = timeRangeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextMutedSlate
                        )
                    )
                }
            }

            Text(
                text = timeBlock.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.25).sp
                ),
                color = SoftOffWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Editorial Routine Row in Timeline with Bordered Pill Tags & Tactile Action Pill.
 */
@Composable
fun RoutineTimelineRow(
    routine: RoutineItemData,
    scheduledTimestamp: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val timeStr = remember(scheduledTimestamp) {
        Instant.ofEpochMilli(scheduledTimestamp).atZone(cachedZoneId).format(timeRangeFormatter)
    }
    val isCompleted = routine.totalSteps > 0 && routine.completedSteps >= routine.totalSteps

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .springPressScale(interactionSource = interactionSource, pressedScale = 0.975f)
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = SoftOffWhite)
            ) { onClick() },
        shape = RoundedCornerShape(24.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CompactMetadataPill(
                        text = "Routine",
                        containerColor = SlatePill,
                        contentColor = SoftOffWhite,
                        borderColor = SlateBorder,
                        dotColor = if (isCompleted) AccentMint else AccentAmber
                    )
                    CompactMetadataPill(
                        text = "${routine.completedSteps}/${routine.totalSteps} steps",
                        containerColor = Color.Transparent,
                        contentColor = TextMutedSlate,
                        borderColor = SlateBorder
                    )
                }

                Text(
                    text = "$timeStr • ${routine.durationText}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMutedSlate
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = routine.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.25).sp
                    ),
                    color = SoftOffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isCompleted) SoftMintPill else SoftWhitePill,
                    border = if (isCompleted) BorderStroke(1.dp, AccentMint.copy(alpha = 0.35f)) else null
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isCompleted) "Done" else "Start",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = if (isCompleted) SoftMintText else Color.White
                        )
                        Icon(
                            imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Routine",
                            tint = if (isCompleted) SoftMintText else Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Editorial Habit Card in Timeline with Subtle Amber Streak Pill, Spring Press, & Sage-Mint Checkbox.
 */
@Composable
fun HabitTimelineRow(
    habit: Habit,
    isCompleted: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val habitAlpha by animateFloatAsState(
        targetValue = if (isCompleted) 0.68f else 1f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "habitRowAlpha"
    )
    val completionScale by animateFloatAsState(
        targetValue = if (isCompleted) 0.99f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "habitCompletionScale"
    )
    val cardBgColor by animateColorAsState(
        targetValue = if (isCompleted) SlateCardCompleted else SlateCard,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "habitCardBgColor"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .springPressScale(interactionSource = interactionSource, pressedScale = 0.975f)
            .graphicsLayer {
                alpha = habitAlpha
                scaleX = completionScale
                scaleY = completionScale
            }
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = SoftOffWhite)
            ) {
                if (onClick != null) onClick() else onToggle()
            },
        shape = RoundedCornerShape(24.dp),
        color = cardBgColor,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = if (isCompleted) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CompactMetadataPill(
                        text = "Daily Habit",
                        containerColor = SlatePill,
                        contentColor = SoftOffWhite,
                        borderColor = SlateBorder,
                        dotColor = if (isCompleted) AccentMint else null
                    )
                    if (habit.streakCount > 0) {
                        CompactMetadataPill(
                            text = "${habit.streakCount}d streak",
                            containerColor = SoftButterPill,
                            contentColor = SoftButterText,
                            borderColor = AccentAmber.copy(alpha = 0.30f),
                            dotColor = AccentAmber
                        )
                    }
                }

                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.25).sp
                    ),
                    textDecoration = if (isCompleted) TextDecoration.LineThrough else null,
                    color = if (isCompleted) TextMutedSlate else SoftOffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            GoogleTasksCheckbox(
                checked = isCompleted,
                onCheckedChange = onToggle,
                checkedColor = AccentMint,
                uncheckedBorderColor = Color(0xFFC8CEDB)
            )
        }
    }
}

