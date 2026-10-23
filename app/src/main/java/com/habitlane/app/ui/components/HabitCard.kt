package com.habitlane.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.domain.models.Habit
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald

/**
 * Borderless Habit Item Row sitting directly on the canvas (No "Card Soup").
 * - 12dp vertical padding
 * - 20dp circular animated checkbox on the left
 * - 15sp SemiBold title + 12sp #94A3B8 metadata
 * - Compact streak/duration pill on the right
 * - 0.5dp hairline divider
 */
@Composable
fun HabitCard(
    habit: Habit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val rowAlpha by animateFloatAsState(
        targetValue = if (habit.isCompletedToday) 0.48f else 1f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "habitItemRowAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = VividEmerald)
            ) { onToggle() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                GoogleTasksCheckbox(
                    checked = habit.isCompletedToday,
                    onCheckedChange = onToggle,
                    checkedColor = VividEmerald,
                    uncheckedBorderColor = TextMutedSlate.copy(alpha = 0.55f)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habit.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        textDecoration = if (habit.isCompletedToday) TextDecoration.LineThrough else null,
                        color = if (habit.isCompletedToday) TextMutedSlate else extendedColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (habit.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = habit.description,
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

            CompactMetadataPill(
                text = "${habit.streakCount}d",
                containerColor = extendedColors.pillBackground,
                contentColor = TextMutedSlate
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(start = 54.dp, end = 20.dp),
            thickness = 0.5.dp,
            color = extendedColors.divider
        )
    }
}
