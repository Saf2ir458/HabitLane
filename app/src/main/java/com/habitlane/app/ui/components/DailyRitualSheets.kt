package com.habitlane.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.data.local.MomentumState
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.ui.theme.AmberGold
import com.habitlane.app.ui.theme.CleanCyan
import com.habitlane.app.ui.theme.ElectricIndigo
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald

@Composable
fun MomentumRitualBanner(
    momentum: MomentumState,
    todayTasks: List<TaskItem>,
    onOpenMorningSheet: () -> Unit,
    onOpenEveningSheet: () -> Unit,
    onDismissShieldNotice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val topThreeTasks = todayTasks.filter { it.id in momentum.topThreeTaskIds }
    val completedTopThree = topThreeTasks.count { it.isCompleted }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 3-Day Grace Shield Activated Notice (if user missed 1-3 days and was protected)
        if (momentum.shieldProtectedGapDays > 0) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CleanCyan.copy(alpha = 0.12f),
                border = BorderStroke(0.5.dp, CleanCyan.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(CleanCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Streak Shield",
                                tint = CleanCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Streak Shield Protected Your ${momentum.streakDays}d Streak!",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = extendedColors.textPrimary
                            )
                            Text(
                                text = "Covered ${momentum.shieldProtectedGapDays} away day(s). Welcome back — Phoenix Comeback unlocked.",
                                style = MaterialTheme.typography.bodySmall,
                                color = extendedColors.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Text(
                        text = "Got it",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = CleanCyan,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onDismissShieldNotice() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Dual Ritual Cards Row: Morning Top-3 Kickoff + Evening Wind-Down
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Morning Top-3 Kickoff Card
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onOpenMorningSheet() },
                shape = RoundedCornerShape(14.dp),
                color = extendedColors.surface,
                border = BorderStroke(
                    width = 0.5.dp,
                    color = if (momentum.isMorningPlanDoneToday) VividEmerald.copy(alpha = 0.4f) else extendedColors.divider
                )
            ) {
                Column(
                    modifier = Modifier.padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(
                                    if (momentum.isMorningPlanDoneToday) VividEmerald.copy(alpha = 0.15f)
                                    else AmberGold.copy(alpha = 0.15f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (momentum.isMorningPlanDoneToday) Icons.Default.Star else Icons.Default.WbSunny,
                                contentDescription = "Morning Top-3",
                                tint = if (momentum.isMorningPlanDoneToday) VividEmerald else AmberGold,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = if (momentum.isMorningPlanDoneToday) VividEmerald.copy(alpha = 0.14f) else ElectricIndigo.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (momentum.isMorningPlanDoneToday) {
                                    "$completedTopThree/${topThreeTasks.size.coerceAtLeast(1)} Done"
                                } else {
                                    "+25 XP"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (momentum.isMorningPlanDoneToday) VividEmerald else ElectricIndigo,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = if (momentum.isMorningPlanDoneToday) "Top-3 Focus Locked" else "Morning Top-3 Plan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = extendedColors.textPrimary,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = if (momentum.isMorningPlanDoneToday) {
                            if (momentum.isTopThreeBonusClaimedToday) "All Top-3 crushed (+50 XP)!"
                            else "Finish all 3 for +50 XP bonus"
                        } else {
                            "Pick 3 priority wins for today"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedSlate,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Evening Review Ritual Card
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onOpenEveningSheet() },
                shape = RoundedCornerShape(14.dp),
                color = extendedColors.surface,
                border = BorderStroke(
                    width = 0.5.dp,
                    color = if (momentum.isEveningReviewDoneToday) VividEmerald.copy(alpha = 0.4f) else extendedColors.divider
                )
            ) {
                Column(
                    modifier = Modifier.padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(
                                    if (momentum.isEveningReviewDoneToday) VividEmerald.copy(alpha = 0.15f)
                                    else ElectricIndigo.copy(alpha = 0.15f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (momentum.isEveningReviewDoneToday) Icons.Default.CheckCircle else Icons.Default.NightsStay,
                                contentDescription = "Evening Review",
                                tint = if (momentum.isEveningReviewDoneToday) VividEmerald else ElectricIndigo,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = if (momentum.isEveningReviewDoneToday) VividEmerald.copy(alpha = 0.14f) else ElectricIndigo.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (momentum.isEveningReviewDoneToday) {
                                    momentum.todayMood ?: "Done"
                                } else {
                                    "+40 XP"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (momentum.isEveningReviewDoneToday) VividEmerald else ElectricIndigo,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = if (momentum.isEveningReviewDoneToday) "Day Wrapped Up" else "Evening Wind-Down",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = extendedColors.textPrimary,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = if (momentum.isEveningReviewDoneToday) {
                            "Streak safe • Ready for tomorrow"
                        } else {
                            "60-sec reflection & clean rollover"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedSlate,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MorningTopThreeSheet(
    todayTasks: List<TaskItem>,
    initialSelectedIds: Set<Long>,
    onQuickCreateTask: (String) -> Unit,
    onLockInTopThree: (Set<Long>) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = HabitLaneTheme.extendedColors
    var selectedIds by remember(initialSelectedIds) { mutableStateOf(initialSelectedIds) }
    var quickTaskTitle by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extendedColors.surface,
        scrimColor = Color.Black.copy(alpha = 0.6f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AmberGold.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WbSunny,
                        contentDescription = null,
                        tint = AmberGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Morning Top-3 Kickoff",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = extendedColors.textPrimary
                    )
                    Text(
                        text = "Choose up to 3 non-negotiable wins for today (+25 XP now, +50 XP when all 3 are done).",
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            // Inline Quick Task Adder so user can add priority tasks without leaving the ritual
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = quickTaskTitle,
                    onValueChange = { quickTaskTitle = it },
                    placeholder = {
                        Text(
                            text = "Add a priority task for today...",
                            color = extendedColors.textTertiary,
                            fontSize = 13.sp
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = extendedColors.textPrimary,
                        unfocusedTextColor = extendedColors.textPrimary,
                        focusedBorderColor = ElectricIndigo,
                        unfocusedBorderColor = extendedColors.divider,
                        focusedContainerColor = extendedColors.pillBackground,
                        unfocusedContainerColor = extendedColors.pillBackground
                    )
                )

                Button(
                    onClick = {
                        if (quickTaskTitle.isNotBlank()) {
                            onQuickCreateTask(quickTaskTitle.trim())
                            quickTaskTitle = ""
                        }
                    },
                    enabled = quickTaskTitle.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricIndigo,
                        contentColor = Color.White,
                        disabledContainerColor = extendedColors.pillBackground
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Text("+ Add", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }

            if (todayTasks.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extendedColors.pillBackground,
                    border = BorderStroke(0.5.dp, extendedColors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No tasks scheduled for today yet. Add 1–3 priority tasks above to lock in your Morning Plan!",
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.textSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SELECT UP TO 3 TASKS (${selectedIds.size}/3)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextMutedSlate,
                        letterSpacing = 1.sp,
                        fontSize = 11.sp
                    )

                    todayTasks.take(8).forEach { task ->
                        val isPicked = task.id in selectedIds
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedIds = if (isPicked) {
                                        selectedIds - task.id
                                    } else if (selectedIds.size < 3) {
                                        selectedIds + task.id
                                    } else {
                                        selectedIds
                                    }
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isPicked) ElectricIndigo.copy(alpha = 0.12f) else extendedColors.pillBackground,
                            border = BorderStroke(
                                width = if (isPicked) 1.dp else 0.5.dp,
                                color = if (isPicked) ElectricIndigo else extendedColors.divider
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (isPicked) AmberGold else TextMutedSlate.copy(alpha = 0.45f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = extendedColors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                CompactMetadataPill(
                                    text = "${task.durationMinutes}m",
                                    containerColor = extendedColors.surface,
                                    contentColor = if (isPicked) ElectricIndigo else TextMutedSlate
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { onLockInTopThree(selectedIds) },
                enabled = selectedIds.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricIndigo,
                    contentColor = Color.White,
                    disabledContainerColor = extendedColors.pillBackground
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Lock In Top-${selectedIds.size.coerceAtLeast(1)} Focus (+25 XP)",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EveningReviewSheet(
    completedTasksCount: Int,
    unfinishedTasksCount: Int,
    todayXpEarned: Int,
    initialMood: String?,
    onCompleteReview: (mood: String, rolloverUnfinishedToTomorrow: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = HabitLaneTheme.extendedColors

    val moods = listOf(
        "⚡ In Flow",
        "🌿 Calm",
        "🔥 Stretched",
        "🌙 Recharging"
    )
    var selectedMood by remember { mutableStateOf(initialMood ?: moods.first()) }
    var rolloverRemaining by remember { mutableStateOf(unfinishedTasksCount > 0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extendedColors.surface,
        scrimColor = Color.Black.copy(alpha = 0.6f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ElectricIndigo.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.NightsStay,
                        contentDescription = null,
                        tint = ElectricIndigo,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Evening Wind-Down Ritual",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = extendedColors.textPrimary
                    )
                    Text(
                        text = "Close out today's loop guilt-free and protect your streak (+40 XP).",
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            // Today's Snapshot Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = extendedColors.pillBackground,
                    border = BorderStroke(0.5.dp, extendedColors.divider)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "COMPLETED TODAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMutedSlate,
                            fontSize = 10.sp
                        )
                        Text(
                            text = "$completedTasksCount tasks",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = VividEmerald
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = extendedColors.pillBackground,
                    border = BorderStroke(0.5.dp, extendedColors.divider)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "XP EARNED TODAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMutedSlate,
                            fontSize = 10.sp
                        )
                        Text(
                            text = "+$todayXpEarned XP",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ElectricIndigo
                        )
                    }
                }
            }

            // Mood / Energy Check-In
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "HOW DID TODAY FEEL?",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = TextMutedSlate,
                    letterSpacing = 1.sp,
                    fontSize = 11.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    moods.forEach { mood ->
                        val isSelected = selectedMood == mood
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedMood = mood },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) ElectricIndigo else extendedColors.pillBackground,
                            border = BorderStroke(
                                0.5.dp,
                                if (isSelected) ElectricIndigo else extendedColors.divider
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mood,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else extendedColors.textPrimary,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Clean Rollover Toggle if there are unfinished tasks
            if (unfinishedTasksCount > 0) {
                HorizontalDivider(thickness = 0.5.dp, color = extendedColors.divider)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Roll $unfinishedTasksCount unfinished task(s) to tomorrow",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = extendedColors.textPrimary
                        )
                        Text(
                            text = "Start tomorrow at 9:00 AM with a clean slate",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedSlate,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = rolloverRemaining,
                        onCheckedChange = { rolloverRemaining = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ElectricIndigo
                        )
                    )
                }
            }

            Button(
                onClick = { onCompleteReview(selectedMood, rolloverRemaining) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricIndigo,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Complete Evening Wrap-Up (+40 XP)",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
