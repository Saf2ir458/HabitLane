package com.habitlane.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.ui.theme.ElectricIndigo
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.SoftButterPill
import com.habitlane.app.ui.theme.SoftButterText
import com.habitlane.app.ui.theme.SoftLavenderAccent
import com.habitlane.app.ui.theme.SoftLavenderPill
import com.habitlane.app.ui.theme.SoftMintPill
import com.habitlane.app.ui.theme.SoftMintText
import com.habitlane.app.ui.theme.SoftPeachAccent
import com.habitlane.app.ui.theme.SoftPeachLight
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald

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
 * Clean White Rounded Routine Card (Reference Photo 2 & 4).
 */
@Composable
fun RoutineCard(
    routine: RoutineItemData,
    onStepClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors

    val (icon: ImageVector, iconBg, iconTint) = when (routine.iconType.lowercase()) {
        "morning" -> Triple(Icons.Default.WbSunny, SoftButterPill, SoftButterText)
        "study" -> Triple(Icons.AutoMirrored.Filled.MenuBook, SoftLavenderPill, SoftLavenderAccent)
        "workout" -> Triple(Icons.Default.FitnessCenter, SoftPeachLight, SoftPeachAccent)
        else -> Triple(Icons.Default.NightsStay, SoftLavenderPill, ElectricIndigo)
    }

    val progress = if (routine.totalSteps > 0) {
        (routine.completedSteps.toFloat() / routine.totalSteps.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val isAllCompleted = routine.totalSteps > 0 && routine.completedSteps >= routine.totalSteps
    val activeAccent = if (isAllCompleted) VividEmerald else ElectricIndigo

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = activeAccent)
            ) { onStepClick() },
        shape = RoundedCornerShape(22.dp),
        color = extendedColors.surface,
        border = BorderStroke(0.8.dp, extendedColors.divider)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isAllCompleted) SoftMintPill else iconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = routine.title,
                            tint = if (isAllCompleted) SoftMintText else iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = routine.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = extendedColors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${routine.category} • ${routine.completedSteps}/${routine.totalSteps} steps • ${routine.durationText}",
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
                        .background(if (isAllCompleted) SoftMintPill else extendedColors.pillBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isAllCompleted) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Routine",
                        tint = if (isAllCompleted) SoftMintText else extendedColors.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress.coerceAtLeast(0.04f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = activeAccent,
                trackColor = extendedColors.pillBackground,
                strokeCap = StrokeCap.Round
            )
        }
    }
}
