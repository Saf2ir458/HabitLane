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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.ui.theme.HabitLaneTheme

private val M3SurfaceContainer = Color(0xFF1A1C1E)
private val M3SurfaceContainerHighest = Color(0xFF2B2D30)
private val M3TextPrimary = Color(0xFFE3E3E3)
private val M3TextSecondary = Color(0xFF9AA0A6)
private val M3Success = Color(0xFF81C995)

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

    val accentColor = runCatching { Color(android.graphics.Color.parseColor(routine.accentColorHex)) }
        .getOrDefault(extendedColors.primaryIndigoLight)

    val progress = if (routine.totalSteps > 0) {
        (routine.completedSteps.toFloat() / routine.totalSteps.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val isAllCompleted = routine.completedSteps >= routine.totalSteps

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accentColor)
            ) { onStepClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = M3SurfaceContainer),
        border = null,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accentColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = routine.title,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = routine.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = M3TextPrimary,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${routine.durationText} • ${routine.totalSteps} steps",
                            style = MaterialTheme.typography.bodySmall,
                            color = M3TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                // Progress Step Badge Pill
                Surface(
                    shape = CircleShape,
                    color = if (isAllCompleted) M3Success.copy(alpha = 0.15f) else M3SurfaceContainerHighest
                ) {
                    Text(
                        text = "${routine.completedSteps}/${routine.totalSteps}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = if (isAllCompleted) M3Success else M3TextSecondary,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            // Material 3 Linear Track
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = if (isAllCompleted) M3Success else accentColor,
                trackColor = M3SurfaceContainerHighest,
                strokeCap = StrokeCap.Round
            )
        }
    }
}
