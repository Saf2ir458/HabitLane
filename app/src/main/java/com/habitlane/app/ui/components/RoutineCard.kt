package com.habitlane.app.ui.components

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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
 * Borderless Routine Row sitting directly on the canvas (No "Card Soup").
 * - 12dp vertical padding
 * - 20dp circular icon indicator on the left
 * - 15sp SemiBold title + 12sp #94A3B8 metadata
 * - Compact duration / progress pill on the right
 * - 0.5dp hairline divider
 */
@Composable
fun RoutineCard(
    routine: RoutineItemData,
    onStepClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors

    val icon: ImageVector = when (routine.iconType.lowercase()) {
        "morning" -> Icons.Default.WbSunny
        "study" -> Icons.AutoMirrored.Filled.MenuBook
        "workout" -> Icons.Default.FitnessCenter
        else -> Icons.Default.NightsStay
    }

    val progress = if (routine.totalSteps > 0) {
        (routine.completedSteps.toFloat() / routine.totalSteps.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val isAllCompleted = routine.totalSteps > 0 && routine.completedSteps >= routine.totalSteps
    val activeAccent = if (isAllCompleted) VividEmerald else ElectricIndigo

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = activeAccent)
            ) { onStepClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(activeAccent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = routine.title,
                            tint = activeAccent,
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
                            text = "${routine.category} • ${routine.completedSteps}/${routine.totalSteps} steps",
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
                    text = routine.durationText,
                    containerColor = if (isAllCompleted) VividEmerald.copy(alpha = 0.14f) else extendedColors.pillBackground,
                    contentColor = if (isAllCompleted) VividEmerald else TextMutedSlate
                )
            }

            // Ultra-thin 2dp progress track aligned with title column
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 34.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp)),
                color = activeAccent,
                trackColor = extendedColors.pillBackground,
                strokeCap = StrokeCap.Round
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(start = 54.dp, end = 20.dp),
            thickness = 0.5.dp,
            color = extendedColors.divider
        )
    }
}
