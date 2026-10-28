package com.habitlane.app.ui.screens.tasks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.ui.components.EditTaskSheet
import com.habitlane.app.ui.components.GoogleQuickAddSheet
import com.habitlane.app.ui.components.ObsidianGlassIconButton
import com.habitlane.app.ui.components.ObsidianTopStageBox
import com.habitlane.app.ui.components.SwipeToDeleteRow
import com.habitlane.app.ui.components.TaskTimelineCard
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.util.SoundManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    modifier: Modifier = Modifier,
    viewModel: TasksViewModel = viewModel(),
    onFocusTask: (TaskItem) -> Unit = {},
    onOpenVoiceAssistant: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val extendedColors = HabitLaneTheme.extendedColors
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val soundManager = remember { SoundManager.getInstance(context) }

    var showBottomSheet by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(false) }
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
            },
            onStartFocus = { updatedTask ->
                onFocusTask(updatedTask)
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
            item(key = "tasks_obsidian_top_stage") {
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
                                Column {
                                    Text(
                                        text = "Tasks",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 24.sp,
                                            letterSpacing = (-0.4).sp
                                        ),
                                        color = DeepInk
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Focus-ready execution queue",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 12.sp
                                        ),
                                        color = TextMutedSlate
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ObsidianGlassIconButton(
                                        icon = Icons.Default.Search,
                                        contentDescription = "Search Tasks",
                                        isActive = showSearchBar || uiState.searchQuery.isNotBlank(),
                                        onClick = {
                                            if (showSearchBar && uiState.searchQuery.isNotBlank()) {
                                                viewModel.setSearchQuery("")
                                            }
                                            showSearchBar = !showSearchBar
                                        }
                                    )

                                    ObsidianGlassIconButton(
                                        icon = Icons.Default.Mic,
                                        contentDescription = "Voice Add Task",
                                        onClick = { onOpenVoiceAssistant() }
                                    )

                                    ObsidianGlassIconButton(
                                        icon = Icons.Default.Add,
                                        contentDescription = "Add Task",
                                        onClick = { showBottomSheet = true }
                                    )
                                }
                            }

                            // Soft Light Mode Segmented Filter Switcher
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFE9ECF2),
                                border = BorderStroke(1.dp, Color(0xFFE1E5ED)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val filters = listOf(
                                        TaskFilter.ALL to "Active",
                                        TaskFilter.TODAY to "Today",
                                        TaskFilter.UPCOMING to "Upcoming",
                                        TaskFilter.COMPLETED to "Completed"
                                    )
                                    filters.forEach { (filter, label) ->
                                        val isSelected = uiState.selectedFilter == filter
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(CircleShape)
                                                .clickable { viewModel.setFilter(filter) },
                                            shape = CircleShape,
                                            color = if (isSelected) Color.White else Color.Transparent,
                                            shadowElevation = if (isSelected) 1.dp else 0.dp
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 9.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) DeepInk else TextMutedSlate,
                                                    fontSize = 11.5.sp,
                                                    maxLines = 1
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
                                    .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Smart Auto-Schedule Card inside the White Sheet
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(22.dp),
                                    color = Color(0xFFF3F4F7),
                                    border = BorderStroke(1.dp, Color(0xFFE4E7EE))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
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
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color.White),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = DeepInk,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = "Smart Auto-Schedule",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = DeepInk,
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
                                            colors = ButtonDefaults.buttonColors(containerColor = DeepInk),
                                            shape = CircleShape,
                                            enabled = !uiState.isScheduling,
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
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

                                // Expandable Search Field
                                if (showSearchBar || uiState.searchQuery.isNotBlank()) {
                                    AnimatedVisibility(visible = true) {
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
                                            trailingIcon = {
                                                if (uiState.searchQuery.isNotEmpty()) {
                                                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                                        Icon(
                                                            imageVector = Icons.Default.Close,
                                                            contentDescription = "Clear Search",
                                                            tint = TextMutedSlate
                                                        )
                                                    }
                                                }
                                            },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(18.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedContainerColor = Color(0xFFF3F4F7),
                                                unfocusedContainerColor = Color(0xFFF3F4F7),
                                                focusedBorderColor = DeepInk,
                                                unfocusedBorderColor = Color(0xFFE4E7EE),
                                                focusedTextColor = extendedColors.textPrimary,
                                                unfocusedTextColor = extendedColors.textPrimary
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (uiState.tasks.isEmpty()) {
                item(key = "tasks_empty") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFFF3F4F7),
                        border = BorderStroke(1.dp, Color(0xFFE4E7EE))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 44.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Your lane is clear today. Tap + in the bottom dock to add a task.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMutedSlate,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(
                    items = uiState.tasks,
                    key = { it.id },
                    contentType = { "task_item" }
                ) { task ->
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
                        TaskTimelineCard(
                            task = task,
                            isTopThree = task.priority >= 3,
                            onToggle = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                soundManager.playCheckClick()
                                viewModel.toggleTask(task)
                            },
                            onStartFocus = { onFocusTask(task) },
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
