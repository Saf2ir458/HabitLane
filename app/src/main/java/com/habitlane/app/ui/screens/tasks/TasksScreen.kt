package com.habitlane.app.ui.screens.tasks

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.ui.components.EditTaskSheet
import com.habitlane.app.ui.components.GoogleQuickAddSheet
import com.habitlane.app.ui.components.GoogleTasksCheckbox
import com.habitlane.app.ui.components.SwipeToDeleteRow
import com.habitlane.app.ui.theme.ElectricIndigo
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald
import com.habitlane.app.ui.util.SoundManager
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    modifier: Modifier = Modifier,
    viewModel: TasksViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val extendedColors = HabitLaneTheme.extendedColors
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val soundManager = remember { SoundManager.getInstance(context) }

    var showBottomSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }

    LaunchedEffect(uiState.scheduleSuccessMessage) {
        uiState.scheduleSuccessMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearScheduleMessage()
        }
    }

    editingTask?.let { task ->
        EditTaskSheet(
            task = task,
            onDismiss = { editingTask = null },
            onSave = { updated ->
                viewModel.updateTask(updated)
                editingTask = null
            },
            onDelete = { toDelete ->
                editingTask = null
                viewModel.deleteTask(toDelete)
                scope.launch {
                    val res = snackbarHostState.showSnackbar(
                        message = "Deleted \"${toDelete.title}\"",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Short
                    )
                    if (res == SnackbarResult.ActionPerformed) {
                        viewModel.restoreTask(toDelete)
                    }
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = extendedColors.canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showBottomSheet = true },
                containerColor = ElectricIndigo,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 88.dp)
                    .shadow(elevation = 8.dp, shape = CircleShape)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Tasks",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 24.sp,
                            letterSpacing = (-0.5).sp
                        ),
                        color = extendedColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Manage your execution flow with priority filters",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedSlate
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search tasks...", color = TextMutedSlate) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = TextMutedSlate
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = extendedColors.surface,
                        unfocusedContainerColor = extendedColors.surface,
                        focusedBorderColor = ElectricIndigo,
                        unfocusedBorderColor = extendedColors.divider,
                        focusedTextColor = extendedColors.textPrimary,
                        unfocusedTextColor = extendedColors.textPrimary
                    )
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val filters = listOf(
                        TaskFilter.ALL to "All",
                        TaskFilter.TODAY to "Today",
                        TaskFilter.UPCOMING to "Upcoming",
                        TaskFilter.COMPLETED to "Completed"
                    )
                    items(filters) { (filter, label) ->
                        val isSelected = uiState.selectedFilter == filter
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { viewModel.setFilter(filter) },
                            shape = CircleShape,
                            color = if (isSelected) ElectricIndigo else extendedColors.surface,
                            border = BorderStroke(0.5.dp, if (isSelected) ElectricIndigo else extendedColors.divider)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextMutedSlate,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = extendedColors.surface,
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(VividEmerald.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = VividEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Smart Auto-Schedule",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = extendedColors.textPrimary,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Slot pending tasks into free calendar gaps",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMutedSlate,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.autoScheduleToday() },
                            colors = ButtonDefaults.buttonColors(containerColor = VividEmerald),
                            shape = RoundedCornerShape(10.dp),
                            enabled = !uiState.isScheduling,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            if (uiState.isScheduling) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Text("Schedule", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            if (uiState.tasks.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Your lane is clear today. Tap + to add a task.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMutedSlate,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(
                    items = uiState.tasks,
                    key = { it.id },
                    contentType = { "task_item" }
                ) { task ->
                    SwipeToDeleteRow(
                        onDelete = {
                            viewModel.deleteTask(task)
                            scope.launch {
                                val res = snackbarHostState.showSnackbar(
                                    message = "Deleted \"${task.title}\"",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short
                                )
                                if (res == SnackbarResult.ActionPerformed) {
                                    viewModel.restoreTask(task)
                                }
                            }
                        }
                    ) {
                        RoutineFlowTaskCard(
                            task = task,
                            onToggle = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                soundManager.playCheckClick()
                                viewModel.toggleTask(task)
                            },
                            onClick = { editingTask = task }
                        )
                    }
                }
            }
        }

        if (showBottomSheet) {
            GoogleQuickAddSheet(
                onDismiss = { showBottomSheet = false },
                onSaveTask = { title, durationMinutes, priority ->
                    viewModel.addTask(
                        title = title,
                        durationMinutes = durationMinutes,
                        priority = priority
                    )
                    showBottomSheet = false
                }
            )
        }
    }
}

@Composable
fun RoutineFlowTaskCard(
    task: TaskItem,
    onToggle: () -> Unit,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val zoneId = ZoneId.systemDefault()
    val timeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a") }

    val scheduledString = task.scheduledTime?.let {
        val scheduledDate = Instant.ofEpochMilli(it).atZone(zoneId).toLocalDate()
        val today = LocalDate.now()
        val datePrefix = when {
            scheduledDate == today -> "Today"
            scheduledDate == today.minusDays(1) -> "Yesterday"
            else -> scheduledDate.format(DateTimeFormatter.ofPattern("MMM d"))
        }
        "$datePrefix • ${Instant.ofEpochMilli(it).atZone(zoneId).format(timeFormatter)}"
    } ?: task.notes?.takeIf { it.isNotBlank() } ?: "Unscheduled"

    val rowAlpha by animateFloatAsState(
        targetValue = if (task.isCompleted) 0.48f else 1f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "taskCardAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = VividEmerald)
            ) {
                if (onClick != null) onClick() else onToggle()
            }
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
                modifier = Modifier.weight(1f)
            ) {
                GoogleTasksCheckbox(
                    checked = task.isCompleted,
                    onCheckedChange = onToggle,
                    checkedColor = VividEmerald,
                    uncheckedBorderColor = TextMutedSlate.copy(alpha = 0.55f)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                        color = if (task.isCompleted) TextMutedSlate else extendedColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = scheduledString,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            color = TextMutedSlate
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = extendedColors.pillBackground
            ) {
                Text(
                    text = "${task.durationMinutes}m",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMutedSlate
                    ),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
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
