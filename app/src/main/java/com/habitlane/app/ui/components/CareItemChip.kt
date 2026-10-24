package com.habitlane.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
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
import com.habitlane.app.data.local.entity.CareProtocol
import com.habitlane.app.data.local.entity.ProtocolType
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.VividEmerald

@Composable
fun CareItemChip(
    protocol: CareProtocol,
    isCompleted: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val backgroundColor by animateColorAsState(
        targetValue = if (isCompleted) VividEmerald.copy(alpha = 0.16f)
        else extendedColors.surface,
        label = "chipBg"
    )

    val iconText = when (protocol.protocolType) {
        ProtocolType.MEDICATION, ProtocolType.SUPPLEMENT -> "💊"
        ProtocolType.HAIR_CARE -> "✨"
        ProtocolType.SKIN_CARE -> "🧴"
        ProtocolType.CHORE -> "🧹"
    }

    Surface(
        modifier = modifier
            .clip(CircleShape)
            .clickable { onToggle() },
        shape = CircleShape,
        color = backgroundColor,
        shadowElevation = if (isCompleted) 0.dp else 1.dp,
        border = BorderStroke(1.dp, if (isCompleted) VividEmerald.copy(alpha = 0.45f) else extendedColors.divider)
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 12.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (isCompleted) VividEmerald.copy(alpha = 0.2f) else extendedColors.pillBackground),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = iconText,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = protocol.title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (isCompleted) VividEmerald else extendedColors.textPrimary,
                fontSize = 12.5.sp
            )

            if (isCompleted) {
                Spacer(modifier = Modifier.width(7.dp))
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(VividEmerald),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                }
            } else if (!protocol.timeOfDay.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(7.dp))
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF121418)
                ) {
                    Text(
                        text = protocol.timeOfDay,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                    )
                }
            }
        }
    }
}
