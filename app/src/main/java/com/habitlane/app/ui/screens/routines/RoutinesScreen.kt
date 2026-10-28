package com.habitlane.app.ui.screens.routines

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.data.local.entity.FrequencyType
import com.habitlane.app.data.local.entity.Habit
import com.habitlane.app.ui.components.CompactMetadataPill
import com.habitlane.app.ui.components.CreateHabitSheet
import com.habitlane.app.ui.components.CreateRoutineSheet
import com.habitlane.app.ui.components.EditHabitSheet
import com.habitlane.app.ui.components.GoogleTasksCheckbox
import com.habitlane.app.ui.components.ObsidianGlassIconButton
import com.habitlane.app.ui.components.ObsidianTopStageBox
import com.habitlane.app.ui.components.RoutineCard
import com.habitlane.app.ui.components.RoutineItemData
import com.habitlane.app.ui.components.SwipeToDeleteRow
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import com.habitlane.app.ui.components.springPressScale
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.SectionHeaderStyle
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.WarmSunsetOrange
import com.habitlane.app.ui.util.SoundManager
import kotlinx.coroutines.launch

@Composable
fun RoutinesScreen(
    modifier: Modifier = Modifier,
    onRoutineClick: (RoutineItemData) -> Unit = {},
    viewModel: RoutinesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val soundManager = remember { SoundManager.getInstance(context) }

    var showCreateRoutineDialog by remember { mutableStateOf(false) }
    var showCreateHabitDialog by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }

    editingHabit?.let { habit ->
        EditHabitSheet(
            habit = habit,
            onDismiss = { editingHabit = null },
            onSave = { updated ->
                viewModel.updateHabit(updated)
                editingHabit = null
            },
            onDelete = { toDelete ->
                editingHabit = null
                viewModel.deleteHabit(toDelete.id)
                scope.launch {
                    val res = snackbarHostState.showSnackbar(
                        message = "Deleted \"${toDelete.title}\"",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Short
                    )
                    if (res == SnackbarResult.ActionPerformed) {
                        viewModel.restoreHabit(toDelete)
                    }
                }
            }
        )
    }

    if (showCreateRoutineDialog) {
        CreateRoutineSheet(
            onDismiss = { showCreateRoutineDialog = false },
            onSave = { title, cat, iconName, colorHex, steps ->
                viewModel.addRoutine(
                    title = title,
                    category = cat,
                    colorHex = colorHex,
                    iconName = iconName,
                    targetDays = "Mon,Tue,Wed,Thu,Fri,Sat,Sun",
                    steps = steps
                )
                showCreateRoutineDialog = false
            }
        )
    }

    if (showCreateHabitDialog) {
        CreateHabitSheet(
            onDismiss = { showCreateHabitDialog = false },
            onConfirm = { title, freq, color, icon ->
                viewModel.addHabit(title, freq, color, icon)
                showCreateHabitDialog = false
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 136.dp)
        ) {
            // ── 1. Obsidian Top Stage + Curved White Bottom Sheet Top Lip ──
            item(key = "routines_obsidian_top_stage") {
                ObsidianTopStageBox(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Routines & Habits",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 24.sp,
                                            letterSpacing = (-0.4).sp
                                        ),
                                        color = DeepInk
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Build recurring systems and daily rituals",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 12.sp
                                        ),
                                        color = TextMutedSlate
                                    )
                                }

                                ObsidianGlassIconButton(
                                    icon = Icons.Default.Add,
                                    contentDescription = "Add Routine or Habit",
                                    onClick = {
                                        if (uiState.selectedTab == RoutinesTab.ROUTINES) {
                                            showCreateRoutineDialog = true
                                        } else {
                                            showCreateHabitDialog = true
                                        }
                                    }
                                )
                            }

                            // Soft Light Mode Segmented Control: [Routines] [Habits]
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFE9ECF2),
                                border = BorderStroke(1.dp, Color(0xFFE1E5ED)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val isRoutinesActive = uiState.selectedTab == RoutinesTab.ROUTINES
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(50))
                                            .clickable { viewModel.selectTab(RoutinesTab.ROUTINES) },
                                        shape = RoundedCornerShape(50),
                                        color = if (isRoutinesActive) Color.White else Color.Transparent,
                                        shadowElevation = if (isRoutinesActive) 1.dp else 0.dp
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 9.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Repeat,
                                                    contentDescription = null,
                                                    tint = if (isRoutinesActive) DeepInk else TextMutedSlate,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    text = "Routines",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (isRoutinesActive) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isRoutinesActive) DeepInk else TextMutedSlate,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }

                                    val isHabitsActive = uiState.selectedTab == RoutinesTab.HABITS_AND_MEDS
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(50))
                                            .clickable { viewModel.selectTab(RoutinesTab.HABITS_AND_MEDS) },
                                        shape = RoundedCornerShape(50),
                                        color = if (isHabitsActive) Color.White else Color.Transparent,
                                        shadowElevation = if (isHabitsActive) 1.dp else 0.dp
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 9.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.LocalFireDepartment,
                                                    contentDescription = null,
                                                    tint = if (isHabitsActive) Color(0xFFF07855) else TextMutedSlate,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    text = "Habits",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (isHabitsActive) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isHabitsActive) DeepInk else TextMutedSlate,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Curved White Bottom Sheet Top Lip (`RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)`)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                            color = Color.White
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 20.dp, bottom = 8.dp)
                            ) {
                                if (uiState.selectedTab == RoutinesTab.ROUTINES) {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 20.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val categories = listOf("All", "Morning", "Study", "Workout", "Night", "Custom")
                                        items(categories) { category ->
                                            val isSelected = uiState.selectedCategory == category
                                            Surface(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .clickable { viewModel.selectCategory(category) },
                                                shape = CircleShape,
                                                color = if (isSelected) DeepInk else Color(0xFFF3F4F7),
                                                border = BorderStroke(1.dp, if (isSelected) DeepInk else Color(0xFFE4E7EE))
                                            ) {
                                                Text(
                                                    text = category,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                    color = if (isSelected) Color.White else DeepInk,
                                                    fontSize = 12.sp,
                                                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "HABITS & STREAKS",
                                            style = SectionHeaderStyle
                                        )
                                        Text(
                                            text = "${uiState.habits.size} tracked",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMutedSlate
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TAB 1: Routines Content
            if (uiState.selectedTab == RoutinesTab.ROUTINES) {
                if (uiState.routines.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                            EmptyCard(
                                message = "No routines yet. Tap + to create your first routine!",
                                actionText = "Create Routine",
                                onClick = { showCreateRoutineDialog = true }
                            )
                        }
                    }
                } else {
                    items(
                        items = uiState.routines,
                        key = { it.id },
                        contentType = { "routine_card" }
                    ) { routine ->
                        SwipeToDeleteRow(
                            modifier = Modifier.animateItem(
                                fadeInSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing),
                                fadeOutSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
                                placementSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            ),
                            onDelete = {
                                viewModel.deleteRoutine(routine.routineIdLong)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Routine \"${routine.title}\" deleted")
                                }
                            }
                        ) {
                            RoutineCard(
                                routine = routine,
                                onStepClick = { onRoutineClick(routine) }
                            )
                        }
                    }
                }
            }

            // TAB 2: Habits Content
            if (uiState.selectedTab == RoutinesTab.HABITS_AND_MEDS) {
                if (uiState.habits.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                            EmptyCard(
                                message = "No habits created yet. Tap + to build your first habit!",
                                actionText = "Create Habit",
                                onClick = { showCreateHabitDialog = true }
                            )
                        }
                    }
                } else {
                    items(
                        items = uiState.habits,
                        key = { it.habit.id },
                        contentType = { "habit_card" }
                    ) { habitItem ->
                        SwipeToDeleteRow(
                            modifier = Modifier.animateItem(
                                fadeInSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing),
                                fadeOutSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
                                placementSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            ),
                            onDelete = {
                                val deleted = habitItem.habit
                                viewModel.deleteHabit(deleted.id)
                                scope.launch {
                                    val res = snackbarHostState.showSnackbar(
                                        message = "Deleted \"${deleted.title}\"",
                                        actionLabel = "Undo",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        viewModel.restoreHabit(deleted)
                                    }
                                }
                            }
                        ) {
                            HabitStreakCard(
                                item = habitItem,
                                onToggle = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    soundManager.playCheckClick()
                                    viewModel.toggleHabit(habitItem.habit.id)
                                },
                                onClick = { editingHabit = habitItem.habit }
                            )
                        }
                    }
                }

                if (uiState.pillsAndSupplements.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "MEDS & WELLNESS",
                            style = SectionHeaderStyle,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                        )
                    }

                    items(
                        items = uiState.pillsAndSupplements,
                        key = { "care_${it.protocol.id}" },
                        contentType = { "care_card" }
                    ) { item ->
                        Box(
                            modifier = Modifier.animateItem(
                                fadeInSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing),
                                fadeOutSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
                                placementSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        ) {
                            CareItemCard(
                                item = item,
                                accentColor = DeepInk,
                                onToggle = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    soundManager.playCheckClick()
                                    viewModel.toggleCare(item.protocol.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitStreakCard(
    item: HabitDisplayItem,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val habit = item.habit
    val interactionSource = remember { MutableInteractionSource() }
    val cardBg by animateColorAsState(
        targetValue = if (item.isCompletedToday) Color(0xFFF6F7FA) else Color.White,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "habitStreakCardBg"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .springPressScale(interactionSource = interactionSource, pressedScale = 0.975f)
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = DeepInk)
            ) { onClick() },
        shape = RoundedCornerShape(24.dp),
        color = cardBg,
        border = BorderStroke(1.dp, Color(0xFFE4E7EE)),
        shadowElevation = if (item.isCompletedToday) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CompactMetadataPill(
                        text = habit.frequency,
                        containerColor = Color.White.copy(alpha = 0.85f),
                        contentColor = DeepInk,
                        borderColor = Color(0xFFD2D6DF)
                    )
                    CompactMetadataPill(
                        text = item.formattedStreak,
                        containerColor = Color.Transparent,
                        contentColor = Color(0xFF5A606D),
                        borderColor = Color(0xFFD2D6DF)
                    )
                }

                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.25).sp
                    ),
                    color = if (item.isCompletedToday) TextMutedSlate else DeepInk,
                    textDecoration = if (item.isCompletedToday) TextDecoration.LineThrough else TextDecoration.None
                )
            }

            GoogleTasksCheckbox(
                checked = item.isCompletedToday,
                onCheckedChange = onToggle,
                checkedColor = DeepInk,
                uncheckedBorderColor = DeepInk
            )
        }
    }
}

@Composable
private fun EmptyCard(message: String, actionText: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFF3F4F7),
        border = BorderStroke(1.dp, Color(0xFFE4E7EE))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMutedSlate
            )
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepInk,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(50)
            ) {
                Text(actionText, color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun CareItemCard(
    item: CareProtocolItem,
    accentColor: Color,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val protocol = item.protocol

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accentColor)
            ) { onToggle() },
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFF3F4F7),
        border = BorderStroke(1.dp, Color(0xFFE4E7EE))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (protocol.frequencyType == FrequencyType.DAILY)
                            Icons.Default.Medication else Icons.Default.WaterDrop,
                        contentDescription = null,
                        tint = DeepInk,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column {
                    Text(
                        text = protocol.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (item.isCompletedToday) TextMutedSlate else DeepInk,
                        textDecoration = if (item.isCompletedToday) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (!protocol.dosageOrInstructions.isNullOrBlank()) protocol.dosageOrInstructions else item.nextDueDateString,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            color = TextMutedSlate
                        ),
                        maxLines = 1
                    )
                }
            }

            GoogleTasksCheckbox(
                checked = item.isCompletedToday,
                onCheckedChange = onToggle,
                checkedColor = DeepInk,
                uncheckedBorderColor = DeepInk
            )
        }
    }
}
