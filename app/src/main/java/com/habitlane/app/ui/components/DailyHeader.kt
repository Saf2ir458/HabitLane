package com.habitlane.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.habitlane.app.ui.theme.HabitLaneTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DailyHeader(
    modifier: Modifier = Modifier,
    completedCount: Int = 0,
    totalCount: Int = 0
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d"))

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(20.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HabitLane",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.ExtraBold
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(extendedColors.focus.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "FOCUS MODE",
                        style = MaterialTheme.typography.labelMedium,
                        color = extendedColors.focus,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = today,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$completedCount of $totalCount completed",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.accent,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = if (totalCount > 0) "${(completedCount * 100 / totalCount)}% Done" else "All set",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.highlight,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
