package com.habitlane.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.ui.theme.AccentAmber
import com.habitlane.app.ui.theme.AccentMint
import com.habitlane.app.ui.theme.SlateBorder
import com.habitlane.app.ui.theme.SlateCard
import com.habitlane.app.ui.theme.SlatePill
import com.habitlane.app.ui.theme.SoftMintPill
import com.habitlane.app.ui.theme.SoftMintText
import com.habitlane.app.ui.theme.SoftOffWhite
import com.habitlane.app.ui.theme.SoftWhitePill
import com.habitlane.app.ui.theme.TextMutedSlate

@Immutable
data class RoutineItemData(
    val id: String,
    val title: String,
    val category: String,
    val completedSteps: Int,
    val totalSteps: Int,
    val durationText: String,
    val iconType: String,
    val accentColorHex: String,
    val routineIdLong: Long = when (id.lowercase()) {
        "morning", "1" -> 1L
        "study", "2" -> 2L
        "workout", "3" -> 3L
        "night", "4" -> 4L
        else -> id.toLongOrNull() ?: 1L
    }
)

/**
 * Editorial Multi-Tier Routine Card in Softened Light Mode with Top Bordered Pill Tags,
 * Softened Charcoal Title, Spring-Animated Sage-Mint Progress Bar, and Tactile Run Button.
 */
@Composable
fun RoutineCard(
    routine: RoutineItemData,
    onStepClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val icon: ImageVector = when (routine.iconType.lowercase()) {
        "morning" -> Icons.Default.WbSunny
        "study" -> Icons.AutoMirrored.Filled.MenuBook
        "workout" -> Icons.Default.FitnessCenter
        else -> Icons.Default.NightsStay
    }

    val targetProgress = if (routine.totalSteps > 0) {
        (routine.completedSteps.toFloat() / routine.totalSteps.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress.coerceAtLeast(0.06f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "routineProgressAnim"
    )

    val isAllCompleted = routine.totalSteps > 0 && routine.completedSteps >= routine.totalSteps

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .springPressScale(interactionSource = interactionSource, pressedScale = 0.975f)
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = SoftOffWhite)
            ) { onStepClick() },
        shape = RoundedCornerShape(24.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Top Metadata Row: Bordered Category & Step Pills on Left | Duration on Right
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
                        text = routine.category,
                        containerColor = SlatePill,
                        contentColor = SoftOffWhite,
                        borderColor = SlateBorder,
                        dotColor = if (isAllCompleted) AccentMint else AccentAmber
                    )
                    CompactMetadataPill(
                        text = "${routine.completedSteps}/${routine.totalSteps} steps",
                        containerColor = Color.Transparent,
                        contentColor = TextMutedSlate,
                        borderColor = SlateBorder
                    )
                }

                Text(
                    text = routine.durationText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMutedSlate
                    )
                )
            }

            // 2. Middle Row: Squircle Icon + Softened Charcoal Title + Action Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SlatePill)
                            .border(1.dp, SlateBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = routine.title,
                            tint = if (isAllCompleted) AccentMint else SoftOffWhite,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = routine.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-0.25).sp
                            ),
                            color = SoftOffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isAllCompleted) "All steps completed today" else "Tap to run step-by-step flow",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                color = if (isAllCompleted) SoftMintText else TextMutedSlate
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isAllCompleted) SoftMintPill else SoftWhitePill,
                    border = if (isAllCompleted) BorderStroke(1.dp, AccentMint.copy(alpha = 0.35f)) else null
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isAllCompleted) "Done" else "Run",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = if (isAllCompleted) SoftMintText else Color.White
                        )
                        Icon(
                            imageVector = if (isAllCompleted) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Routine",
                            tint = if (isAllCompleted) SoftMintText else Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            // 3. Slim Progress Bar with Sage-Mint fill on soft Alabaster track
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = if (isAllCompleted || targetProgress > 0f) AccentMint else Color(0xFFD0D5E0),
                trackColor = Color(0xFFECEEF4),
                strokeCap = StrokeCap.Round
            )
        }
    }
}
