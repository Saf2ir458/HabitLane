package com.habitlane.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.habitlane.app.ui.theme.HabitLaneTheme

// ── Material 3 tonal elevation palette ──────────────────────────────────────
private val M3SurfaceContainer       = Color(0xFF1A1C1E)
private val M3SurfaceContainerHigh   = Color(0xFF212325)
private val M3SurfaceContainerHighest = Color(0xFF2B2D30)
private val M3Primary               = Color(0xFF8AB4F8)
private val M3Success               = Color(0xFF81C995)
private val M3Cyan                  = Color(0xFF78D9EC)
private val M3TextPrimary           = Color(0xFFE3E3E3)
private val M3TextSecondary         = Color(0xFF9AA0A6)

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

    // Multi-stop Material 3 sweep gradient (Google Blue -> Soft Green -> Calendar Cyan -> Google Blue)
    val ringGradient = remember {
        Brush.sweepGradient(
            listOf(
                M3Primary,
                M3Success,
                M3Cyan,
                M3Primary
            )
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = M3SurfaceContainer),
        border = null,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Circular Progress Ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(136.dp)
            ) {
                Canvas(modifier = Modifier.size(122.dp)) {
                    val strokeWidth = 9.dp.toPx()

                    // Background Track — solid tonal surface
                    drawCircle(
                        color = M3SurfaceContainerHighest,
                        style = Stroke(width = strokeWidth)
                    )

                    // Foreground Sweep Gradient Arc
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

                // Inner Ring Text
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$animatedPercentage%",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = M3TextPrimary,
                        fontSize = 28.sp,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Daily Flow",
                        style = MaterialTheme.typography.labelSmall,
                        color = M3TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            // Stat Summary Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatPill(
                    countText = tasksCount,
                    label = "Tasks",
                    accentColor = M3Cyan
                )
                StatPill(
                    countText = habitsCount,
                    label = "Habits",
                    accentColor = M3Success
                )
                StatPill(
                    countText = routinesCount,
                    label = "Routines",
                    accentColor = M3Primary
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
    Surface(
        shape = CircleShape,
        color = M3SurfaceContainerHigh,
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
                color = M3TextPrimary,
                fontSize = 11.sp
            )
        }
    }
}
