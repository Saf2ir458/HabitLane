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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.shadow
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
import com.habitlane.app.ui.components.EditHabitSheet
import com.habitlane.app.ui.components.GoogleTasksCheckbox
import com.habitlane.app.ui.components.RoutineCard
import com.habitlane.app.ui.components.RoutineItemData
import com.habitlane.app.ui.components.SwipeToDeleteRow
import com.habitlane.app.ui.theme.CleanCyan
import com.habitlane.app.ui.theme.ElectricIndigo
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.SectionHeaderStyle
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald
import com.habitlane.app.ui.util.SoundManager
import kotlinx.coroutines.launch

@Composable
fun RoutinesScreen(
    modifier: Modifier = Modifier,
    onRoutineClick: (RoutineItemData) -> Unit = {},
    viewModel: RoutinesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val extendedColors = HabitLaneTheme.extendedColors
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
        CreateRoutineDialog(
            onDismiss = { showCreateRoutineDialog = false },
            onConfirm = { title, cat, color, icon, days ->
                viewModel.addRoutine(title, cat, color, icon, days)
                showCreateRoutineDialog = false
            }
        )
    }

    if (showCreateHabitDialog) {
        CreateHabitDialog(
            onDismiss = { showCreateHabitDialog = false },
            onConfirm = { title, freq, color, icon ->
                viewModel.addHabit(title, freq, color, icon)
                showCreateHabitDialog = false
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Routines & Habits",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 28.sp,
                                letterSpacing = (-0.6).sp
                            ),
                            color = extendedColors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Build recurring systems and positive daily rituals",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedSlate
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = extendedColors.surface,
                        border = BorderStroke(0.8.dp, extendedColors.divider),
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (uiState.selectedTab == RoutinesTab.ROUTINES) {
                                    showCreateRoutineDialog = true
                                } else {
                                    showCreateHabitDialog = true
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Routine or Habit",
                                tint = ElectricIndigo,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Segmented Top Tab Control [Routines] [Habits]
            item {
                Surface(
                    shape = CircleShape,
                    color = extendedColors.surface,
                    border = BorderStroke(0.8.dp, extendedColors.divider),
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
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { viewModel.selectTab(RoutinesTab.ROUTINES) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isRoutinesActive) ElectricIndigo else Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Repeat,
                                        contentDescription = null,
                                        tint = if (isRoutinesActive) Color.White else TextMutedSlate,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Routines",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isRoutinesActive) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isRoutinesActive) Color.White else TextMutedSlate,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        val isHabitsActive = uiState.selectedTab == RoutinesTab.HABITS_AND_MEDS
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { viewModel.selectTab(RoutinesTab.HABITS_AND_MEDS) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isHabitsActive) ElectricIndigo else Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = if (isHabitsActive) Color.White else TextMutedSlate,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Habits",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isHabitsActive) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isHabitsActive) Color.White else TextMutedSlate,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // TAB 1: Routines Content
            if (uiState.selectedTab == RoutinesTab.ROUTINES) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val categories = listOf("All", "Morning", "Study", "Workout", "Night", "Custom")
                        items(categories) { category ->
                            val isSelected = uiState.selectedCategory == category
                            Surface(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { viewModel.selectCategory(category) },
                                shape = CircleShape,
                                color = if (isSelected) ElectricIndigo else extendedColors.surface,
                                border = BorderStroke(0.5.dp, if (isSelected) ElectricIndigo else extendedColors.divider)
                            ) {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else TextMutedSlate,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                if (uiState.routines.isEmpty()) {
                    item {
                        EmptyCard(
                            message = "No routines yet. Tap + to create your first routine!",
                            actionText = "Create Routine",
                            onClick = { showCreateRoutineDialog = true }
                        )
                    }
                } else {
                    items(
                        items = uiState.routines,
                        key = { it.id },
                        contentType = { "routine_card" }
                    ) { routine ->
                        SwipeToDeleteRow(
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
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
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

                if (uiState.habits.isEmpty()) {
                    item {
                        EmptyCard(
                            message = "No habits created yet. Tap + to build your first habit!",
                            actionText = "Create Habit",
                            onClick = { showCreateHabitDialog = true }
                        )
                    }
                } else {
                    items(
                        items = uiState.habits,
                        key = { it.habit.id },
                        contentType = { "habit_card" }
                    ) { habitItem ->
                        SwipeToDeleteRow(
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
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "MEDS & WELLNESS",
                            style = SectionHeaderStyle
                        )
                    }

                    items(
                        items = uiState.pillsAndSupplements,
                        key = { "care_${it.protocol.id}" },
                        contentType = { "care_card" }
                    ) { item ->
                        CareItemCard(
                            item = item,
                            accentColor = CleanCyan,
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

@Composable
private fun HabitStreakCard(
    item: HabitDisplayItem,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val habit = item.habit

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = VividEmerald)
            ) { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            GoogleTasksCheckbox(
                checked = item.isCompletedToday,
                onCheckedChange = onToggle,
                checkedColor = VividEmerald
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = if (item.isCompletedToday) TextMutedSlate else extendedColors.textPrimary,
                    textDecoration = if (item.isCompletedToday) TextDecoration.LineThrough else TextDecoration.None
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${habit.frequency} • Best: ${habit.bestStreak}d",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        color = TextMutedSlate
                    )
                )
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (item.isCompletedToday) VividEmerald.copy(alpha = 0.14f) else extendedColors.pillBackground
            ) {
                Text(
                    text = item.formattedStreak,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = if (item.isCompletedToday) VividEmerald else TextMutedSlate,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(start = 38.dp),
            thickness = 0.5.dp,
            color = extendedColors.divider
        )
    }
}

@Composable
private fun EmptyCard(message: String, actionText: String, onClick: () -> Unit) {
    val extendedColors = HabitLaneTheme.extendedColors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = extendedColors.surface,
        border = BorderStroke(0.5.dp, extendedColors.divider)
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
                    containerColor = ElectricIndigo,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(actionText, color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun CreateRoutineDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, category: String, color: String, icon: String, days: String) -> Unit
) {
    val extendedColors = HabitLaneTheme.extendedColors
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Morning") }
    var selectedColor by remember { mutableStateOf("#FF6B2B") }
    val targetDays = "Mon,Tue,Wed,Thu,Fri,Sat,Sun"

    val categories = listOf("Morning", "Study", "Workout", "Night", "Custom")
    val colors = listOf("#FF6B2B", "#10B981", "#38BDF8", "#F59E0B", "#F43F5E")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extendedColors.surface,
        title = {
            Text(
                text = "Create Routine",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = extendedColors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Routine Title (e.g. Evening Reset)", color = TextMutedSlate) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = extendedColors.textPrimary,
                        unfocusedTextColor = extendedColors.textPrimary,
                        focusedBorderColor = ElectricIndigo,
                        unfocusedBorderColor = extendedColors.divider,
                        focusedContainerColor = extendedColors.pillBackground,
                        unfocusedContainerColor = extendedColors.pillBackground
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Category", style = MaterialTheme.typography.labelSmall, color = TextMutedSlate)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        val isSelected = selectedCategory == cat
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) ElectricIndigo else extendedColors.pillBackground,
                            modifier = Modifier.clickable { selectedCategory = cat }
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color.White else TextMutedSlate,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Text("Accent Color", style = MaterialTheme.typography.labelSmall, color = TextMutedSlate)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    colors.forEach { hex ->
                        val color = Color(android.graphics.Color.parseColor(hex))
                        val isSelected = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    BorderStroke(2.dp, if (isSelected) extendedColors.textPrimary else Color.Transparent),
                                    CircleShape
                                )
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val icon = selectedCategory.lowercase()
                        onConfirm(title, selectedCategory, selectedColor, icon, targetDays)
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricIndigo,
                    contentColor = Color.White
                )
            ) {
                Text("Create Routine", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMutedSlate)
            }
        }
    )
}

@Composable
private fun CreateHabitDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, frequency: String, color: String, icon: String) -> Unit
) {
    val extendedColors = HabitLaneTheme.extendedColors
    var title by remember { mutableStateOf("") }
    var selectedFrequency by remember { mutableStateOf("DAILY") }
    var selectedColor by remember { mutableStateOf("#10B981") }

    val frequencies = listOf("DAILY", "WEEKLY")
    val colors = listOf("#10B981", "#FF6B2B", "#38BDF8", "#F59E0B", "#F43F5E")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extendedColors.surface,
        title = {
            Text(
                text = "Create Habit",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = extendedColors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Habit Title (e.g. 10m Meditation)", color = TextMutedSlate) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = extendedColors.textPrimary,
                        unfocusedTextColor = extendedColors.textPrimary,
                        focusedBorderColor = ElectricIndigo,
                        unfocusedBorderColor = extendedColors.divider,
                        focusedContainerColor = extendedColors.pillBackground,
                        unfocusedContainerColor = extendedColors.pillBackground
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Frequency", style = MaterialTheme.typography.labelSmall, color = TextMutedSlate)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    frequencies.forEach { freq ->
                        val isSelected = selectedFrequency == freq
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) ElectricIndigo else extendedColors.pillBackground,
                            modifier = Modifier.clickable { selectedFrequency = freq }
                        ) {
                            Text(
                                text = freq,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color.White else TextMutedSlate,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Text("Color", style = MaterialTheme.typography.labelSmall, color = TextMutedSlate)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    colors.forEach { hex ->
                        val color = Color(android.graphics.Color.parseColor(hex))
                        val isSelected = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    BorderStroke(2.dp, if (isSelected) extendedColors.textPrimary else Color.Transparent),
                                    CircleShape
                                )
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title, selectedFrequency, selectedColor, "check")
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricIndigo,
                    contentColor = Color.White
                )
            ) {
                Text("Create Habit", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMutedSlate)
            }
        }
    )
}

@Composable
fun CareItemCard(
    item: CareProtocolItem,
    accentColor: Color,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val protocol = item.protocol

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accentColor)
            ) { onToggle() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (protocol.frequencyType == FrequencyType.DAILY)
                            Icons.Default.Medication else Icons.Default.WaterDrop,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(12.dp)
                    )
                }

                Column {
                    Text(
                        text = protocol.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (item.isCompletedToday) TextMutedSlate else extendedColors.textPrimary,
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
                checkedColor = accentColor
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(start = 38.dp),
            thickness = 0.5.dp,
            color = extendedColors.divider
        )
    }
}
