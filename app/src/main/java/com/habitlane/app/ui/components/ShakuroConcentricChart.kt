package com.habitlane.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.ShakuroBlue
import com.habitlane.app.ui.theme.ShakuroOrange
import com.habitlane.app.ui.theme.ShakuroTeal
import com.habitlane.app.ui.theme.ShakuroTextDark
import com.habitlane.app.ui.theme.ShakuroTextMuted

data class RingStat(
    val label: String,
    val percentage: Int,
    val color: Color
)

/**
 * Concentric Multi-Ring Progress Widget faithful to the Shakuro reference design.
 * Features 3 concentric circular arcs (Blue, Orange, Teal) with rounded caps and a
 * clean legend on the right.
 */
@Composable
fun ShakuroConcentricChart(
    outerProgress: Float,
    middleProgress: Float,
    innerProgress: Float,
    outerLabel: String = "All Tasks",
    middleLabel: String = "Meetings",
    innerLabel: String = "Trip",
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors

    val animOuter by animateFloatAsState(
        targetValue = outerProgress.coerceIn(0f, 1f),
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "animOuter"
    )
    val animMiddle by animateFloatAsState(
        targetValue = middleProgress.coerceIn(0f, 1f),
        animationSpec = tween(850, easing = FastOutSlowInEasing),
        label = "animMiddle"
    )
    val animInner by animateFloatAsState(
        targetValue = innerProgress.coerceIn(0f, 1f),
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "animInner"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = extendedColors.surface,
        border = BorderStroke(1.dp, extendedColors.divider),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Concentric Rings Graphic
            Box(
                modifier = Modifier.size(130.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = Color(0xFFF1F4F9)
                Canvas(modifier = Modifier.size(126.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val strokeWidth = 7.dp.toPx()
                    val gap = 11.dp.toPx()

                    val maxSweep = 270f
                    val startAngle = 135f

                    // Outer Ring (Blue)
                    val rOuter = (size.width - strokeWidth) / 2f
                    drawArc(
                        color = trackColor,
                        startAngle = startAngle,
                        sweepAngle = maxSweep,
                        useCenter = false,
                        topLeft = Offset(center.x - rOuter, center.y - rOuter),
                        size = Size(rOuter * 2, rOuter * 2),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    if (animOuter > 0f) {
                        drawArc(
                            color = ShakuroBlue,
                            startAngle = startAngle,
                            sweepAngle = maxSweep * animOuter,
                            useCenter = false,
                            topLeft = Offset(center.x - rOuter, center.y - rOuter),
                            size = Size(rOuter * 2, rOuter * 2),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    // Middle Ring (Orange)
                    val rMiddle = rOuter - gap
                    drawArc(
                        color = trackColor,
                        startAngle = startAngle,
                        sweepAngle = maxSweep,
                        useCenter = false,
                        topLeft = Offset(center.x - rMiddle, center.y - rMiddle),
                        size = Size(rMiddle * 2, rMiddle * 2),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    if (animMiddle > 0f) {
                        drawArc(
                            color = ShakuroOrange,
                            startAngle = startAngle,
                            sweepAngle = maxSweep * animMiddle,
                            useCenter = false,
                            topLeft = Offset(center.x - rMiddle, center.y - rMiddle),
                            size = Size(rMiddle * 2, rMiddle * 2),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    // Inner Ring (Teal)
                    val rInner = rMiddle - gap
                    drawArc(
                        color = trackColor,
                        startAngle = startAngle,
                        sweepAngle = maxSweep,
                        useCenter = false,
                        topLeft = Offset(center.x - rInner, center.y - rInner),
                        size = Size(rInner * 2, rInner * 2),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    if (animInner > 0f) {
                        drawArc(
                            color = ShakuroTeal,
                            startAngle = startAngle,
                            sweepAngle = maxSweep * animInner,
                            useCenter = false,
                            topLeft = Offset(center.x - rInner, center.y - rInner),
                            size = Size(rInner * 2, rInner * 2),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Legend column matching reference
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LegendRow(
                    dotColor = ShakuroBlue,
                    label = outerLabel,
                    percentage = (outerProgress * 100).toInt()
                )
                LegendRow(
                    dotColor = ShakuroOrange,
                    label = middleLabel,
                    percentage = (middleProgress * 100).toInt()
                )
                LegendRow(
                    dotColor = ShakuroTeal,
                    label = innerLabel,
                    percentage = (innerProgress * 100).toInt()
                )
            }
        }
    }
}

@Composable
private fun LegendRow(
    dotColor: Color,
    label: String,
    percentage: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = ShakuroTextDark
                )
            )
        }
        Text(
            text = "$percentage%",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = ShakuroTextMuted
            )
        )
    }
}

