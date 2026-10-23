package com.habitlane.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.ui.theme.HabitLaneTheme

val DURATION_OPTIONS = listOf(
    5 to "5m",
    15 to "15m",
    30 to "30m",
    45 to "45m",
    60 to "1h"
)

@Composable
fun DurationPicker(
    selectedDurationMinutes: Int,
    onDurationSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DURATION_OPTIONS.forEach { (minutes, label) ->
            val isSelected = selectedDurationMinutes == minutes

            val chipBg by animateColorAsState(
                targetValue = if (isSelected) extendedColors.accent.copy(alpha = 0.2f)
                else extendedColors.container,
                label = "durationBg"
            )

            val chipBorder by animateColorAsState(
                targetValue = if (isSelected) extendedColors.accent
                else extendedColors.cardBorder,
                label = "durationBorder"
            )

            val chipTextColor by animateColorAsState(
                targetValue = if (isSelected) extendedColors.accent
                else MaterialTheme.colorScheme.onSurfaceVariant,
                label = "durationText"
            )

            Surface(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onDurationSelected(minutes) },
                shape = CircleShape,
                color = chipBg,
                border = BorderStroke(1.dp, chipBorder)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = chipTextColor,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
