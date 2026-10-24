package com.habitlane.app.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.ui.theme.CleanCyan
import com.habitlane.app.ui.theme.ElectricIndigo
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.VividEmerald
import com.habitlane.app.ui.theme.WarmSunsetOrange

import androidx.compose.material.icons.filled.Mic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddMenuSheet(
    onDismiss: () -> Unit,
    onSelectTask: () -> Unit,
    onSelectTimeBlock: () -> Unit,
    onSelectRoutine: () -> Unit,
    onSelectHabit: (() -> Unit)? = null,
    onSelectMedication: (() -> Unit)? = null,
    onSelectVoiceTask: (() -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = HabitLaneTheme.extendedColors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extendedColors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(extendedColors.textTertiary.copy(alpha = 0.4f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = "Quick Create",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = extendedColors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Add a new item to your daily execution flow",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Option 0: Voice AI Task (Natural Language Voice-to-Task)
            if (onSelectVoiceTask != null) {
                QuickAddOptionCard(
                    title = "Voice AI Task",
                    subtitle = "Say e.g. \"Solve math homework tomorrow 1 hour high priority\"",
                    icon = Icons.Default.Mic,
                    accentColor = WarmSunsetOrange,
                    onClick = {
                        onDismiss()
                        onSelectVoiceTask()
                    }
                )
            }

            // Option 1: New Task
            QuickAddOptionCard(
                title = "New Task",
                subtitle = "Checklist item with duration & priority auto-scheduling",
                icon = Icons.Default.Checklist,
                accentColor = WarmSunsetOrange,
                onClick = {
                    onDismiss()
                    onSelectTask()
                }
            )

            // Option 2: Time Block (TimeTune-style)
            QuickAddOptionCard(
                title = "Time Block",
                subtitle = "Dedicated calendar block with start & end times",
                icon = Icons.Default.Schedule,
                accentColor = CleanCyan,
                onClick = {
                    onDismiss()
                    onSelectTimeBlock()
                }
            )

            // Option 3: New Routine
            QuickAddOptionCard(
                title = "New Routine",
                subtitle = "Multi-step repeatable sequence (Morning, Study, Gym)",
                icon = Icons.Default.Repeat,
                accentColor = VividEmerald,
                onClick = {
                    onDismiss()
                    onSelectRoutine()
                }
            )

            // Option 4: New Daily Habit
            if (onSelectHabit != null) {
                QuickAddOptionCard(
                    title = "Daily Habit",
                    subtitle = "Recurring daily or weekly streak habit",
                    icon = Icons.Default.Checklist,
                    accentColor = ElectricIndigo,
                    onClick = {
                        onDismiss()
                        onSelectHabit()
                    }
                )
            }

            // Option 5: Medication or Supplement
            if (onSelectMedication != null) {
                QuickAddOptionCard(
                    title = "Medication or Supplement",
                    subtitle = "Dosage, meal guidance (e.g. After breakfast) & exact dose alarms",
                    icon = Icons.Default.Medication,
                    accentColor = WarmSunsetOrange,
                    onClick = {
                        onDismiss()
                        onSelectMedication()
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QuickAddOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    val extendedColors = HabitLaneTheme.extendedColors

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accentColor)
            ) { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = extendedColors.pillBackground),
        border = BorderStroke(0.5.dp, extendedColors.divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = extendedColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.textSecondary,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = extendedColors.textTertiary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
