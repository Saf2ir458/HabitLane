package com.habitlane.app.ui.screens.routines

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.data.local.entity.RoutineStep
import com.habitlane.app.ui.components.GoogleTasksCheckbox
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.LuxuryCardBrush
import com.habitlane.app.ui.theme.SectionHeaderStyle

@Composable
fun RoutineDetailScreen(
    routineId: Long,
    routineTitle: String,
    accentColorHex: String = "#6366F1",
    onBackClick: () -> Unit,
    viewModel: RoutineDetailViewModel = viewModel()
) {
    LaunchedEffect(routineId, routineTitle, accentColorHex) {
        viewModel.initialize(routineId, routineTitle, accentColorHex)
    }

    val uiState by viewModel.uiState.collectAsState()
    val extendedColors = HabitLaneTheme.extendedColors
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val soundManager = remember { SoundManager.getInstance(context) }

    val accentColor = remember(accentColorHex) {
        runCatching { Color(android.graphics.Color.parseColor(accentColorHex)) }
            .getOrDefault(extendedColors.primaryIndigoLight)
    }

    val durationOptions = remember { listOf(2, 5, 10, 15, 30) }
    var newStepTitle by remember { mutableStateOf("") }
    var selectedDuration by remember { mutableIntStateOf(5) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Color(0xFF212325),
            title = {
                Text(
                    text = "Delete Routine?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFE3E3E3)
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete '${uiState.routineTitle}' and all of its steps? This cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF9AA0A6)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteRoutine(onDeleted = onBackClick)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF28B82))
                ) {
                    Text("Delete", color = Color(0xFF101214), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = Color(0xFF9AA0A6))
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF101214),
        topBar = {
            // Top Bar
            Surface(
                color = Color(0xFF1A1C1E),
                border = null
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFFE3E3E3)
                            )
                        }
                        Column {
                            Text(
                                text = routineTitle.ifBlank { uiState.routineTitle },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFE3E3E3)
                            )
                            Text(
                                text = "Routine Steps & Flow",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9AA0A6),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.resetAllSteps() }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset All",
                                tint = Color(0xFF9AA0A6)
                            )
                        }
                        IconButton(
                            onClick = { showDeleteDialog = true }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Routine",
                                tint = Color(0xFFF28B82)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Add Step Section (Bottom Panel)
            Surface(
                color = Color(0xFF212325),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                border = null,
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Add a new step",
                        style = SectionHeaderStyle
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newStepTitle,
                            onValueChange = { newStepTitle = it },
                            placeholder = {
                                Text(
                                    text = "Step title (e.g. Meditate)",
                                    color = Color(0xFF9AA0A6),
                                    fontSize = 13.sp
                                )
                            },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFFE3E3E3),
                                unfocusedTextColor = Color(0xFFE3E3E3),
                                focusedBorderColor = accentColor,
                                unfocusedBorderColor = Color(0xFF2B2D30),
                                focusedContainerColor = Color(0xFF1A1C1E),
                                unfocusedContainerColor = Color(0xFF1A1C1E)
                            )
                        )

                        Button(
                            onClick = {
                                if (newStepTitle.isNotBlank()) {
                                    viewModel.addStep(newStepTitle, selectedDuration)
                                    newStepTitle = ""
                                }
                            },
                            enabled = newStepTitle.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = Color(0xFF101214),
                                disabledContainerColor = Color(0xFF1A1C1E)
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Step", tint = Color(0xFF101214))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", fontWeight = FontWeight.SemiBold, color = Color(0xFF101214))
                        }
                    }

                    // Duration Picker Chips: [2m, 5m, 10m, 15m, 30m]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Duration:",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF9AA0A6)
                        )
                        durationOptions.forEach { duration ->
                            val isSelected = selectedDuration == duration
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) accentColor.copy(alpha = 0.25f) else Color(0xFF1A1C1E),
                                modifier = Modifier.clickable { selectedDuration = duration }
                            ) {
                                Text(
                                    text = "${duration}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) accentColor else Color(0xFF9AA0A6),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Progress Summary Card
            item {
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
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${uiState.completedStepsCount} of ${uiState.totalStepsCount} steps completed",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFE3E3E3)
                                )
                                Text(
                                    text = "Total estimated time: ${uiState.totalDurationMinutes} min",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF9AA0A6)
                                )
                            }

                            val animatedPercentage by animateFloatAsState(
                                targetValue = uiState.completionPercentage * 100f,
                                animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
                                label = "percentage"
                            )

                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF2B2D30)
                            ) {
                                Text(
                                    text = "${animatedPercentage.toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFE3E3E3),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        val animatedProgress by animateFloatAsState(
                            targetValue = uiState.completionPercentage,
                            animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
                            label = "progressBar"
                        )

                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = accentColor,
                            trackColor = Color(0xFF2B2D30),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }

            // Steps List Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Steps sequence",
                        style = SectionHeaderStyle
                    )
                    Text(
                        text = "${uiState.steps.size} items",
                        style = SectionHeaderStyle
                    )
                }
            }

            // Empty state
            if (uiState.steps.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No steps added yet. Add one below!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF9AA0A6)
                        )
                    }
                }
            }

            // Steps List items
            items(
                items = uiState.steps,
                key = { it.id },
                contentType = { "routine_step" }
            ) { step ->
                RoutineStepItem(
                    step = step,
                    accentColor = accentColor,
                    onToggle = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (!step.isCompleted && uiState.completedStepsCount + 1 >= uiState.totalStepsCount) {
                            soundManager.playCompleteChime()
                        } else {
                            soundManager.playCheckClick()
                        }
                        viewModel.toggleStep(step)
                    },
                    onDelete = { viewModel.deleteStep(step) }
                )
            }
        }
    }
}

@Composable
private fun RoutineStepItem(
    step: RoutineStep,
    accentColor: Color,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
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
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            // Google Tasks animated checkbox
            GoogleTasksCheckbox(
                checked = step.isCompleted,
                onCheckedChange = onToggle,
                checkedColor = accentColor
            )

            // Title & Strike-through
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Normal,
                    color = if (step.isCompleted) Color(0xFF5F6368) else Color(0xFFE3E3E3),
                    textDecoration = if (step.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
            }

            // Duration Pill (e.g., "5m")
            Surface(
                shape = CircleShape,
                color = Color(0xFF2B2D30)
            ) {
                Text(
                    text = "${step.durationMinutes}m",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (step.isCompleted) Color(0xFF5F6368) else Color(0xFF9AA0A6),
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            // Delete Step Icon
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Delete Step",
                    tint = Color(0xFF5F6368),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
