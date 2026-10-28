package com.habitlane.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.habitlane.app.data.local.XpGainRewardEvent
import com.habitlane.app.ui.theme.AmberGold
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.WarmSunsetOrange
import kotlin.math.cos
import kotlin.math.sin

/**
 * +XP & Combo Multiplier Celebration Modal dressed in the split-card visual skin of `image_11ee8144.png`:
 * - Centered rounded white modal card (`28.dp` radius) over a soft dimmed backdrop
 * - Luminous top header with sunbeam rays, twinkling 4-point stars, and a glowing 3D golden "XP" coin medallion
 * - Crisp white bottom section with "You've earned +XX XP", 3-step Task/Timer Combo Multiplier chain,
 *   level progress bar, and tactile orange pill CTA button ("Got It").
 */
@Composable
fun XpElixirCelebrationModal(
    event: XpGainRewardEvent,
    onDismiss: () -> Unit
) {
    var selectedPreviewTier by remember(event.id) {
        mutableIntStateOf(
            when {
                event.multiplier >= 3.0f -> 3
                event.multiplier >= 2.0f -> 2
                else -> 1
            }
        )
    }

    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(event.id) {
        entered = true
    }

    val animatedLevelProgress by animateFloatAsState(
        targetValue = if (entered) event.newLevelInfo.levelProgress.coerceIn(0.08f, 1f) else 0.04f,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "xpLevelBarAnim"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "xpCoinShimmer")
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulsePhase"
    )
    val rayAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rayAngle"
    )

    val activeMultiplierText = when (selectedPreviewTier) {
        3 -> "x3.0"
        2 -> "x2.0"
        else -> "x1.5"
    }

    val remainingForNextBoost = (3 - event.comboCountToday).coerceAtLeast(1)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x99121418))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .testTag("xp_elixir_celebration_modal"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                shadowElevation = 20.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // ── Top Illuminated Header with Sunbeams, Twinkling Stars & 3D Golden "XP" Medallion ──
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(206.dp)
                            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF1A1C22),
                                        Color(0xFF343842),
                                        Color(0xFFECEEF2)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        XpMedallionBurstCanvas(
                            pulsePhase = pulsePhase,
                            rayAngle = rayAngle
                        )

                        // Top-left Multiplier Pill & Top-right Close Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.26f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "Lvl ${event.newLevelInfo.level} • $activeMultiplierText Boost",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                )
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.24f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // Center 3D Golden "XP" Coin Emblem
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "XP",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 36.sp,
                                    letterSpacing = (-1.0).sp
                                ),
                                color = Color(0xFFB45309)
                            )
                        }
                    }

                    // ── Pure White Bottom Body (Exact match to right screen of `image_11ee8144.png`) ──
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "You've earned ${event.xpEarned} XP",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 23.sp,
                                    letterSpacing = (-0.5).sp
                                ),
                                color = DeepInk,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = buildAnnotatedString {
                                    append("Complete ")
                                    withStyle(
                                        SpanStyle(
                                            color = DeepInk,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    ) {
                                        append("$remainingForNextBoost more task or timer")
                                    }
                                    append("\nto multiply your XP up to ")
                                    withStyle(
                                        SpanStyle(
                                            color = WarmSunsetOrange,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    ) {
                                        append("$activeMultiplierText!")
                                    }
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp
                                ),
                                color = TextMutedSlate,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Compact 3-Step Multiplier Selector Pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val tiers = listOf(
                                Triple(1, "x1.5 XP", "2 Tasks"),
                                Triple(2, "x2.0 XP", "3 Tasks"),
                                Triple(3, "x3.0 XP", "4+ Tasks")
                            )
                            tiers.forEach { (tierId, multLabel, desc) ->
                                val isSelected = selectedPreviewTier == tierId
                                val isUnlocked = event.comboCountToday >= (tierId + 1) || event.flaskTier >= tierId
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = when {
                                        isSelected -> WarmSunsetOrange.copy(alpha = 0.12f)
                                        isUnlocked -> Color(0xFFEDEFF3)
                                        else -> Color(0xFFF5F6F8)
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected) 1.4.dp else 1.dp,
                                        color = if (isSelected) WarmSunsetOrange else Color(0xFFECEEF3)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedPreviewTier = tierId }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isUnlocked) Icons.Default.Check else Icons.Default.Timer,
                                                contentDescription = null,
                                                tint = WarmSunsetOrange,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = multLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.sp
                                                ),
                                                color = if (isSelected) WarmSunsetOrange else DeepInk,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                        Text(
                                            text = desc,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = TextMutedSlate,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }

                        // Level Progress Bar
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${event.newLevelInfo.rankTitle} • ${event.newLevelInfo.currentXp} XP",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = TextMutedSlate
                                )
                                Text(
                                    text = "${event.newLevelInfo.xpNeededForNextLevel - event.newLevelInfo.xpIntoCurrentLevel} XP to Lvl ${event.newLevelInfo.level + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = WarmSunsetOrange
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFF2F4F7))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedLevelProgress)
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(WarmSunsetOrange, AmberGold)
                                            )
                                        )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        // Compact Tactile Orange Pill Button ("Got It" from `image_11ee8144.png`)
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmSunsetOrange,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 4.dp,
                                pressedElevation = 1.dp
                            ),
                            modifier = Modifier
                                .width(190.dp)
                                .height(48.dp)
                                .testTag("xp_elixir_continue_button")
                        ) {
                            Text(
                                text = "Got It",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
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

@Composable
private fun XpMedallionBurstCanvas(
    pulsePhase: Float,
    rayAngle: Float
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val coinRadius = 46.dp.toPx()
        val pulseScale = 1f + pulsePhase * 0.05f

        // 1. Soft radial sunbeam rays (matching `image_11ee8144.png`)
        val rayCount = 12
        val maxRayLen = size.maxDimension * 0.58f
        for (i in 0 until rayCount) {
            val baseDeg = rayAngle + i * (360f / rayCount)
            val rad1 = Math.toRadians((baseDeg - 7f).toDouble())
            val rad2 = Math.toRadians((baseDeg + 7f).toDouble())
            val rayPath = Path().apply {
                moveTo(center.x, center.y)
                lineTo(
                    center.x + (maxRayLen * cos(rad1)).toFloat(),
                    center.y + (maxRayLen * sin(rad1)).toFloat()
                )
                lineTo(
                    center.x + (maxRayLen * cos(rad2)).toFloat(),
                    center.y + (maxRayLen * sin(rad2)).toFloat()
                )
                close()
            }
            drawPath(
                path = rayPath,
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.34f),
                        Color.White.copy(alpha = 0.0f)
                    ),
                    center = center,
                    radius = maxRayLen
                )
            )
        }

        // 2. Twinkling white 4-point stars around the coin
        val starOffsets = listOf(
            Triple(-68.dp.toPx(), -34.dp.toPx(), 7.dp.toPx()),
            Triple(-44.dp.toPx(), -58.dp.toPx(), 5.dp.toPx()),
            Triple(0f, -68.dp.toPx(), 6.dp.toPx()),
            Triple(48.dp.toPx(), -54.dp.toPx(), 6.5.dp.toPx()),
            Triple(70.dp.toPx(), -26.dp.toPx(), 7.5.dp.toPx()),
            Triple(-62.dp.toPx(), 24.dp.toPx(), 5.dp.toPx()),
            Triple(64.dp.toPx(), 26.dp.toPx(), 5.5.dp.toPx())
        )
        starOffsets.forEach { (dx, dy, r) ->
            val sx = center.x + dx
            val sy = center.y + dy
            val starPath = Path().apply {
                moveTo(sx, sy - r)
                quadraticTo(sx, sy, sx + r, sy)
                quadraticTo(sx, sy, sx, sy + r)
                quadraticTo(sx, sy, sx - r, sy)
                quadraticTo(sx, sy, sx, sy - r)
                close()
            }
            drawPath(path = starPath, color = Color.White.copy(alpha = 0.92f))
        }

        // 3. Outer platinum-silver glow aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFE2E5EC).copy(alpha = 0.55f),
                    Color.Transparent
                ),
                center = center,
                radius = coinRadius * 1.55f * pulseScale
            ),
            radius = coinRadius * 1.55f * pulseScale,
            center = center
        )

        // 4. Outer 3D Platinum-Gunmetal Medallion Rim
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFF3F4F7),
                    Color(0xFF9CA3AF),
                    Color(0xFF374151)
                ),
                start = Offset(center.x - coinRadius, center.y - coinRadius),
                end = Offset(center.x + coinRadius, center.y + coinRadius)
            ),
            radius = coinRadius,
            center = center
        )

        // 5. Inner Recessed Medallion Face
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFFFFF),
                    Color(0xFFD1D5DB)
                ),
                start = Offset(center.x - coinRadius * 0.78f, center.y - coinRadius * 0.78f),
                end = Offset(center.x + coinRadius * 0.78f, center.y + coinRadius * 0.78f)
            ),
            radius = coinRadius * 0.78f,
            center = center
        )

        drawCircle(
            color = Color.White.copy(alpha = 0.55f),
            radius = coinRadius * 0.78f,
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}
