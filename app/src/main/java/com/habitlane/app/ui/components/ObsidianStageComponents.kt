package com.habitlane.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.PinchAmberSand
import com.habitlane.app.ui.theme.PinchCoralAccent
import com.habitlane.app.ui.theme.PinchSageEmerald
import com.habitlane.app.ui.theme.PinchSlateBlue
import com.habitlane.app.ui.theme.TextMutedSlate

/**
 * Hardware-accelerated (`graphicsLayer`) spring press-scale modifier.
 * Reads animation state inside the draw/layer phase so press interactions
 * run on the RenderThread at 60/120fps without triggering parent recompositions.
 */
fun Modifier.springPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.965f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "springPressScale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Luminous Light-Mode Alabaster Top Stage with a whisper-soft organic coral & sage
 * ambient aura and silky diagonal light wave.
 */
@Composable
fun ObsidianTopStageBox(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawWithCache {
                val w = size.width
                val h = size.height

                val baseBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF4F6F9),
                        Color(0xFFF6F7FA),
                        Color(0xFFEEF1F6)
                    )
                )

                // Subtle warm coral glow in top-right corner
                val coralAuraBrush = Brush.radialGradient(
                    colors = listOf(
                        PinchCoralAccent.copy(alpha = 0.08f),
                        PinchAmberSand.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.85f, h * 0.16f),
                    radius = (w * 0.65f).coerceAtLeast(1f)
                )

                // Subtle sage-mint glow in top-left corner
                val sageAuraBrush = Brush.radialGradient(
                    colors = listOf(
                        PinchSageEmerald.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.15f, h * 0.25f),
                    radius = (w * 0.55f).coerceAtLeast(1f)
                )

                // Diagonal silk light ribbon
                val silkWavePath = Path().apply {
                    moveTo(w * 0.08f, 0f)
                    cubicTo(
                        w * 0.34f, h * 0.18f,
                        w * 0.28f, h * 0.56f,
                        w * 0.82f, h * 0.88f
                    )
                    lineTo(w, h * 0.70f)
                    cubicTo(
                        w * 0.58f, h * 0.40f,
                        w * 0.52f, h * 0.12f,
                        w * 0.32f, 0f
                    )
                    close()
                }

                val silkWaveBrush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.72f),
                        Color.White.copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    start = Offset(w * 0.15f, 0f),
                    end = Offset(w * 0.78f, h * 0.85f)
                )

                onDrawBehind {
                    drawRect(brush = baseBrush)
                    drawRect(brush = coralAuraBrush)
                    drawRect(brush = sageAuraBrush)
                    drawPath(path = silkWavePath, brush = silkWaveBrush)
                }
            },
        content = content
    )
}

/**
 * Tactile light-mode circular icon button for the top stage header with spring press bounce.
 */
@Composable
fun ObsidianGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 19.dp,
    enabled: Boolean = true,
    isActive: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val containerColor by animateColorAsState(
        targetValue = if (isActive) DeepInk else Color.White,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "glassBtnBg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isActive) Color.White else DeepInk,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "glassBtnTint"
    )
    val activeScale by animateFloatAsState(
        targetValue = if (isActive) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glassBtnActiveScale"
    )

    Surface(
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) DeepInk else Color(0xFFE5E8EF)
        ),
        shadowElevation = 1.dp,
        modifier = modifier
            .size(size)
            .springPressScale(interactionSource = interactionSource, pressedScale = 0.90f)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = DeepInk)
            ) { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier
                    .size(iconSize)
                    .graphicsLayer {
                        scaleX = activeScale
                        scaleY = activeScale
                    }
            )
        }
    }
}

/**
 * Clean, soft-contrast Light Mode Bento Stat Card for the 2x2 top grid.
 * Features a pure white surface, delicate border, a soft-tinted squircle icon badge
 * with a subtle pinch of accent color, tactile spring press-scale, and smooth
 * odometer-style animated metric transitions.
 */
@Composable
fun ObsidianBentoStatCard(
    icon: ImageVector,
    label: String,
    metricValue: String,
    metricUnit: String,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val labelLower = remember(label) { label.lowercase() }
    val accentTint = remember(labelLower) {
        when {
            labelLower.contains("complete") || labelLower.contains("done") -> PinchSageEmerald
            labelLower.contains("streak") || labelLower.contains("habit") -> PinchCoralAccent
            labelLower.contains("level") || labelLower.contains("xp") -> PinchAmberSand
            labelLower.contains("focus") -> PinchSlateBlue
            else -> DeepInk
        }
    }
    val iconWellBg = remember(labelLower) {
        when {
            labelLower.contains("complete") || labelLower.contains("done") -> Color(0xFFEDF8F3)
            labelLower.contains("streak") || labelLower.contains("habit") -> Color(0xFFFEF3EE)
            labelLower.contains("level") || labelLower.contains("xp") -> Color(0xFFFEF8EC)
            labelLower.contains("focus") -> Color(0xFFF0F4FA)
            else -> Color(0xFFF3F4F8)
        }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE9ECF2)),
        shadowElevation = 1.dp,
        modifier = modifier
            .height(112.dp)
            .springPressScale(interactionSource = interactionSource, pressedScale = 0.965f)
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = DeepInk)
            ) { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 15.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Soft-Tinted Squircle Icon Well + Label
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconWellBg)
                        .border(
                            width = 0.8.dp,
                            color = accentTint.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accentTint,
                        modifier = Modifier.size(17.dp)
                    )
                }

                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        letterSpacing = (-0.1).sp
                    ),
                    color = TextMutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Bottom Row: Animated Softened Charcoal Number + Baseline Unit
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AnimatedContent(
                    targetState = metricValue,
                    transitionSpec = {
                        (slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) { height -> height / 2 } + fadeIn(tween(180)))
                            .togetherWith(
                                slideOutVertically(
                                    animationSpec = tween(140, easing = FastOutSlowInEasing)
                                ) { height -> -height / 2 } + fadeOut(tween(120))
                            )
                            .using(SizeTransform(clip = false))
                    },
                    label = "bentoMetricValueAnim"
                ) { animatedValue ->
                    Text(
                        text = animatedValue,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 25.sp,
                            lineHeight = 28.sp,
                            letterSpacing = (-0.5).sp
                        ),
                        color = DeepInk,
                        maxLines = 1
                    )
                }

                Text(
                    text = metricUnit,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = TextMutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
        }
    }
}

/**
 * Architectural diagonal-hatched open time slot card with a subtle coral-accented
 * live playhead line, left triangle pointer, and spring press feedback.
 */
@Composable
fun DiagonalHatchedFreeSlotCard(
    timeLabel: String,
    amPmLabel: String,
    slotTitle: String = "No Task Scheduled",
    slotSubtitle: String = "Tap to schedule a time block",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Time Gutter
        Column(
            modifier = Modifier.width(56.dp),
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

        // Right Diagonal-Hatched Card with Coral-Accented Playhead Line
        Box(
            modifier = Modifier
                .weight(1f)
                .height(68.dp)
                .springPressScale(interactionSource = interactionSource, pressedScale = 0.975f)
                .clip(RoundedCornerShape(20.dp))
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val cr = 20.dp.toPx()
                    val clipRoundPath = Path().apply {
                        addRoundRect(
                            androidx.compose.ui.geometry.RoundRect(
                                left = 0f,
                                top = 0f,
                                right = w,
                                bottom = h,
                                cornerRadius = CornerRadius(cr, cr)
                            )
                        )
                    }

                    val stripeSpacing = 12.dp.toPx()
                    val stripeStroke = 1.2.dp.toPx()

                    // Left triangle playhead pointer path
                    val midY = h * 0.5f
                    val triSize = 6.dp.toPx()
                    val playheadPath = Path().apply {
                        moveTo(0f, midY - triSize)
                        lineTo(triSize * 1.35f, midY)
                        lineTo(0f, midY + triSize)
                        close()
                    }

                    onDrawBehind {
                        clipPath(clipRoundPath) {
                            drawRect(color = Color(0xFFF7F8FB))

                            // 45-degree architectural diagonal hatch lines
                            var x = -h
                            while (x < w + h) {
                                drawLine(
                                    color = Color(0xFFEBEEF4),
                                    start = Offset(x, h),
                                    end = Offset(x + h, 0f),
                                    strokeWidth = stripeStroke
                                )
                                x += stripeSpacing
                            }
                        }

                        // Subtle outer rounded border
                        drawRoundRect(
                            color = Color(0xFFE6E9F0),
                            cornerRadius = CornerRadius(cr, cr),
                            style = Stroke(width = 1.dp.toPx())
                        )

                        // Subtle Warm Coral Playhead Line & Left Triangle Pointer
                        drawLine(
                            color = PinchCoralAccent,
                            start = Offset(triSize, midY),
                            end = Offset(w, midY),
                            strokeWidth = 1.6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawPath(
                            path = playheadPath,
                            color = PinchCoralAccent
                        )
                    }
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = DeepInk)
                ) { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, Color(0xFFE4E7EE)),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = slotTitle,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = DeepInk
                    )
                    Text(
                        text = "• $slotSubtitle",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = TextMutedSlate
                    )
                }
            }
        }
    }
}
