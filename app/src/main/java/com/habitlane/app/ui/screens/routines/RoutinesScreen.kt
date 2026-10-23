package com.habitlane.app.ui.screens.routines

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.habitlane.app.ui.util.SoundManager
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.data.local.entity.Habit
import com.habitlane.app.ui.components.GoogleTasksCheckbox
import com.habitlane.app.ui.components.RoutineCard
import com.habitlane.app.ui.components.RoutineItemData
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.LuxuryCardBrush
import com.habitlane.app.ui.theme.SectionHeaderStyle

@Composable
fun RoutinesScreen(
    modifier: Modifier = Modifier,
    onRoutineClick: (RoutineItemData) -> Unit = {},
    viewModel: RoutinesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val extendedColors = HabitLaneTheme.extendedColors
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val soundManager = remember { SoundManager.getInstance(context) }

    var showCreateRoutineDialog by remember { mutableStateOf(false) }
    var showCreateHabitDialog by remember { mutableStateOf(false) }
    var habitToDelete by remember { mutableStateOf<Habit?>(null) }

    // Habit Deletion Confirmation Dialog
    if (habitToDelete != null) {
        AlertDialog(
            onDismissRequest = { habitToDelete = null },
            containerColor = Color(0xFF212325),
            title = {
                Text(
                    text = "Delete Habit?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFE3E3E3)
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete '${habitToDelete?.title}'? Your streak history will be erased.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF9AA0A6)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        habitToDelete?.let { viewModel.deleteHabit(it.id) }
                        habitToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF28B82))
                ) {
                    Text("Delete", color = Color(0xFF101214), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { habitToDelete = null }) {
                    Text("Cancel", color = Color(0xFF9AA0A6))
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
        containerColor = Color(0xFF101214),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (uiState.selectedTab == RoutinesTab.ROUTINES) {
                        showCreateRoutineDialog = true
                    } else {
                        showCreateHabitDialog = true
                    }
                },
                containerColor = Color(0xFF8AB4F8),
                contentColor = Color(0xFF101214),
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 80.dp)
                    .shadow(elevation = 6.dp, shape = CircleShape)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Item")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, top = 20.dp, end = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Screen Header
            item {
                Column {
                    Text(
                        text = "Routines & Habits",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 26.sp,
                            letterSpacing = (-0.5).sp
                        ),
                        color = Color(0xFFE3E3E3)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Build recurring systems and positive daily rituals.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF9AA0A6)
                    )
                }
            }

            // Segmented Top Tab Control [Routines] [Habits]
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF1A1C1E),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Routines Tab
                        val isRoutinesActive = uiState.selectedTab == RoutinesTab.ROUTINES
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.selectTab(RoutinesTab.ROUTINES) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isRoutinesActive) Color(0xFF8AB4F8) else Color.Transparent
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
                                        tint = if (isRoutinesActive) Color(0xFF101214) else Color(0xFF5F6368),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Routines",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isRoutinesActive) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isRoutinesActive) Color(0xFF101214) else Color(0xFF9AA0A6),
                                        fontSize = 12.sp,
                                        letterSpacing = 0.sp
                                    )
                                }
                            }
                        }

                        // Habits Tab
                        val isHabitsActive = uiState.selectedTab == RoutinesTab.HABITS_AND_MEDS
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.selectTab(RoutinesTab.HABITS_AND_MEDS) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isHabitsActive) Color(0xFF8AB4F8) else Color.Transparent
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
                                        tint = if (isHabitsActive) Color(0xFF101214) else Color(0xFF5F6368),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Habits",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isHabitsActive) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isHabitsActive) Color(0xFF101214) else Color(0xFF9AA0A6),
                                        fontSize = 12.sp,
                                        letterSpacing = 0.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // TAB 1: Routines Content
            if (uiState.selectedTab == RoutinesTab.ROUTINES) {
                // Category Filter Pills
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
                                color = if (isSelected) Color(0xFF8AB4F8) else Color(0xFF1A1C1E)
                            ) {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) Color(0xFF101214) else Color(0xFF9AA0A6),
                                    fontSize = 12.sp,
                                    letterSpacing = 0.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Routines List
                if (uiState.routines.isEmpty()) {
                    item {
                        EmptyCard(
                            message = "No routines found. Tap + to create one!",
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
                        RoutineCard(
                            routine = routine,
                            onStepClick = { onRoutineClick(routine) }
                        )
                    }
                }
            }

            // TAB 2: Habits Content
            if (uiState.selectedTab == RoutinesTab.HABITS_AND_MEDS) {
                // Section: Daily Habit Streaks
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Habits & streaks",
                            style = SectionHeaderStyle
                        )
                        Text(
                            text = "${uiState.habits.size} tracked",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF9AA0A6)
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
                        HabitStreakCard(
                            item = habitItem,
                            onToggle = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                soundManager.playCheckClick()
                                viewModel.toggleHabit(habitItem.habit.id)
                            },
                            onDelete = { habitToDelete = habitItem.habit }
                        )
                    }
                }

                // Section: Pills & Care Protocols
                if (uiState.pillsAndSupplements.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Meds & wellness",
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
                            accentColor = Color(0xFF78D9EC),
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
    onDelete: () -> Unit
) {
    val habit = item.habit

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color(0xFF81C995))
            ) { onToggle() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C1E)),
        border = null,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            // Google Tasks Style Checkbox
            GoogleTasksCheckbox(
                checked = item.isCompletedToday,
                onCheckedChange = onToggle,
                checkedColor = Color(0xFF81C995)
            )

            // Title & Frequency
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (item.isCompletedToday) Color(0xFF5F6368) else Color(0xFFE3E3E3),
                    textDecoration = if (item.isCompletedToday) TextDecoration.LineThrough else TextDecoration.None
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF2B2D30)
                    ) {
                        Text(
                            text = habit.frequency,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF9AA0A6),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (habit.bestStreak > 0) {
                        Text(
                            text = "Best: ${habit.bestStreak}d",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF5F6368),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Streak Badge Pill
            Surface(
                shape = CircleShape,
                color = Color(0xFFFDD663).copy(alpha = 0.15f)
            ) {
                Text(
                    text = item.formattedStreak,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFFDD663),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }

            // Delete Action
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Habit",
                    tint = Color(0xFF5F6368),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyCard(message: String, actionText: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C1E)),
        border = null,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF9AA0A6)
            )
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF8AB4F8),
                    contentColor = Color(0xFF101214)
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(actionText, color = Color(0xFF101214), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun CreateRoutineDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, category: String, color: String, icon: String, days: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Morning") }
    var selectedColor by remember { mutableStateOf("#8AB4F8") }
    var targetDays by remember { mutableStateOf("Mon,Tue,Wed,Thu,Fri,Sat,Sun") }

    val categories = listOf("Morning", "Study", "Workout", "Night", "Custom")
    val colors = listOf("#8AB4F8", "#81C995", "#78D9EC", "#FDD663", "#F28B82", "#A78BFA")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF212325),
        title = {
            Text(
                text = "Create Routine",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFE3E3E3)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Routine Title (e.g. Evening Reset)", color = Color(0xFF9AA0A6)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFFE3E3E3),
                        unfocusedTextColor = Color(0xFFE3E3E3),
                        focusedBorderColor = Color(0xFF8AB4F8),
                        unfocusedBorderColor = Color(0xFF2B2D30),
                        focusedContainerColor = Color(0xFF1A1C1E),
                        unfocusedContainerColor = Color(0xFF1A1C1E)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Category:", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9AA0A6))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        val isSelected = selectedCategory == cat
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) Color(0xFF8AB4F8) else Color(0xFF1A1C1E),
                            modifier = Modifier.clickable { selectedCategory = cat }
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color(0xFF101214) else Color(0xFF9AA0A6),
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Text("Accent Color:", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9AA0A6))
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
                                    BorderStroke(2.dp, if (isSelected) Color.White else Color.Transparent),
                                    CircleShape
                                )
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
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
                    containerColor = Color(0xFF8AB4F8),
                    contentColor = Color(0xFF101214)
                )
            ) {
                Text("Create Routine", color = Color(0xFF101214), fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color(0xFF9AA0A6))
            }
        }
    )
}

@Composable
private fun CreateHabitDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, frequency: String, color: String, icon: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedFrequency by remember { mutableStateOf("DAILY") }
    var selectedColor by remember { mutableStateOf("#81C995") }

    val frequencies = listOf("DAILY", "WEEKLY")
    val colors = listOf("#81C995", "#78D9EC", "#8AB4F8", "#FDD663", "#F28B82")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF212325),
        title = {
            Text(
                text = "Create Habit",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFE3E3E3)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Habit Title (e.g. 10m Meditation)", color = Color(0xFF9AA0A6)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFFE3E3E3),
                        unfocusedTextColor = Color(0xFFE3E3E3),
                        focusedBorderColor = Color(0xFF81C995),
                        unfocusedBorderColor = Color(0xFF2B2D30),
                        focusedContainerColor = Color(0xFF1A1C1E),
                        unfocusedContainerColor = Color(0xFF1A1C1E)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Frequency:", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9AA0A6))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    frequencies.forEach { freq ->
                        val isSelected = selectedFrequency == freq
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) Color(0xFF81C995).copy(alpha = 0.25f) else Color(0xFF1A1C1E),
                            modifier = Modifier.clickable { selectedFrequency = freq }
                        ) {
                            Text(
                                text = freq,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color(0xFF81C995) else Color(0xFF9AA0A6),
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Text("Color:", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9AA0A6))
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
                                    BorderStroke(2.dp, if (isSelected) Color.White else Color.Transparent),
                                    CircleShape
                                )
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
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
                    containerColor = Color(0xFF81C995),
                    contentColor = Color(0xFF101214)
                )
            ) {
                Text("Create Habit", color = Color(0xFF101214), fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color(0xFF9AA0A6))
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
    val protocol = item.protocol

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accentColor)
            ) { onToggle() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C1E)),
        border = null,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(13.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (protocol.frequencyType == com.habitlane.app.data.local.entity.FrequencyType.DAILY)
                            Icons.Default.Medication else Icons.Default.WaterDrop,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Text(
                        text = protocol.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (item.isCompletedToday) Color(0xFF5F6368) else Color(0xFFE3E3E3),
                        textDecoration = if (item.isCompletedToday) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (!protocol.dosageOrInstructions.isNullOrBlank()) protocol.dosageOrInstructions else item.nextDueDateString,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF9AA0A6),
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
    }
}
