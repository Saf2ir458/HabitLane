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

private val M3Success = Color(0xFF81C995)
private val M3SurfaceContainer = Color(0xFF1A1C1E)
private val M3TextPrimary = Color(0xFFE3E3E3)
private val M3TextTertiary = Color(0xFF5F6368)

@Composable
fun CareItemChip(
    protocol: CareProtocol,
    isCompleted: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isCompleted) M3Success.copy(alpha = 0.16f)
        else M3SurfaceContainer,
        label = "chipBg"
    )

    val iconText = when (protocol.protocolType) {
        ProtocolType.MEDICATION -> "💊"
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
        border = null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = iconText,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = protocol.title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isCompleted) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isCompleted) M3Success else M3TextPrimary,
                fontSize = 12.sp
            )

            if (isCompleted) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(M3Success),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = Color(0xFF101214),
                        modifier = Modifier.size(11.dp)
                    )
                }
            } else if (!protocol.timeOfDay.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = protocol.timeOfDay,
                    style = MaterialTheme.typography.labelSmall,
                    color = M3TextTertiary,
                    fontSize = 10.sp
                )
            }
        }
    }
}
