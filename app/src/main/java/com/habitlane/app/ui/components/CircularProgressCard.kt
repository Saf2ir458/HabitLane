package com.habitlane.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.ui.theme.CleanCyan
import com.habitlane.app.ui.theme.ElectricIndigo
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.VividEmerald

@Composable
fun CircularProgressCard(
    completionPercentage: Int,
    tasksCount: String,
    habitsCount: String,
    routinesCount: String,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val progressFloat = (completionPercentage.coerceIn(0, 100)) / 100f

    val animatedProgress by animateFloatAsState(
        targetValue = progressFloat,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "ringProgress"
    )

    val animatedPercentage by animateIntAsState(
        targetValue = completionPercentage.coerceIn(0, 100),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "ringPercentage"
    )

    val ringGradient = remember {
        Brush.sweepGradient(
            listOf(
                ElectricIndigo,
                VividEmerald,
                CleanCyan,
                ElectricIndigo
            )
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = extendedColors.surface,
        border = BorderStroke(0.5.dp, extendedColors.divider)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(136.dp)
            ) {
                val trackColor = extendedColors.pillBackground
                Canvas(modifier = Modifier.size(122.dp)) {
                    val strokeWidth = 9.dp.toPx()

                    drawCircle(
                        color = trackColor,
                        style = Stroke(width = strokeWidth)
                    )

                    if (animatedProgress > 0f) {
                        drawArc(
                            brush = ringGradient,
                            startAngle = -90f,
                            sweepAngle = animatedProgress * 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$animatedPercentage%",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = extendedColors.textPrimary,
                        fontSize = 28.sp,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Daily Flow",
                        style = MaterialTheme.typography.labelSmall,
                        color = extendedColors.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatPill(
                    countText = tasksCount,
                    label = "Tasks",
                    accentColor = CleanCyan
                )
                StatPill(
                    countText = habitsCount,
                    label = "Habits",
                    accentColor = VividEmerald
                )
                StatPill(
                    countText = routinesCount,
                    label = "Routines",
                    accentColor = ElectricIndigo
                )
            }
        }
    }
}

@Composable
private fun StatPill(
    countText: String,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors

    Surface(
        shape = CircleShape,
        color = extendedColors.pillBackground,
        border = BorderStroke(0.5.dp, extendedColors.divider),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Text(
                text = "$countText $label",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = extendedColors.textPrimary,
                fontSize = 11.sp
            )
        }
    }
}
