package com.habitlane.app.ui.screens.tasks

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.ui.components.GoogleQuickAddSheet
import com.habitlane.app.ui.components.GoogleTasksCheckbox
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.util.SoundManager
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val M3SurfaceContainer = Color(0xFF13151B)
private val M3SurfaceContainerHighest = Color(0xFF1A1D24)
private val M3Primary = Color(0xFF4F46E5)
private val M3Success = Color(0xFF10B981)
private val M3TextPrimary = Color(0xFFF8FAFC)
private val M3TextSecondary = Color(0xFF94A3B8)
private val M3TextTertiary = Color(0xFF64748B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    modifier: Modifier = Modifier,
    viewModel: TasksViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val extendedColors = HabitLaneTheme.extendedColors
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val soundManager = remember { SoundManager.getInstance(context) }

    var showBottomSheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.scheduleSuccessMessage) {
        uiState.scheduleSuccessMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearScheduleMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = extendedColors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showBottomSheet = true },
                containerColor = M3Primary,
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
            contentPadding = PaddingValues(start = 16.dp, top = 20.dp, end = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Screen Title
            item {
                Column {
                    Text(
                        text = "Tasks",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 24.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = M3TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Manage your execution flow with priority filters",
                        style = MaterialTheme.typography.bodySmall,
                        color = M3TextSecondary
                    )
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search tasks...", color = M3TextTertiary) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = M3TextTertiary
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = M3SurfaceContainer,
                        unfocusedContainerColor = M3SurfaceContainer,
                        focusedBorderColor = M3Primary,
                        unfocusedBorderColor = M3SurfaceContainerHighest,
                        focusedTextColor = M3TextPrimary,
                        unfocusedTextColor = M3TextPrimary
                    )
                )
            }

            // Filter Tabs Row ([All] [Today] [Upcoming] [Completed])
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                            color = if (isSelected) M3Primary else M3SurfaceContainer
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) Color.White else M3TextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Smart Auto-Schedule Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = M3SurfaceContainer),
                    border = null,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                                    .background(M3Success.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = M3Success,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Smart Auto-Schedule",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = M3TextPrimary,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Slot pending tasks into free calendar gaps",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = M3TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.autoScheduleToday() },
                            colors = ButtonDefaults.buttonColors(containerColor = M3Success),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !uiState.isScheduling,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            if (uiState.isScheduling) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF101214)
                                )
                            } else {
                                Text("Schedule", color = Color(0xFF101214), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Task Items
            if (uiState.tasks.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No tasks found.\nTap + below to add a new task!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = M3TextTertiary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                items(
                    items = uiState.tasks,
                    key = { it.id },
                    contentType = { "task_item" }
                ) { task ->
                    RoutineFlowTaskCard(
                        task = task,
                        onToggle = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            soundManager.playCheckClick()
                            viewModel.toggleTask(task)
                        }
                    )
                }
            }
        }

        // Google-Grade Quick Add Task Modal Bottom Sheet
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
    } ?: "Unscheduled • ${task.durationMinutes}m"

    val (priorityLabel, priorityColor) = when (task.priority) {
        3 -> "High" to extendedColors.coral
        2 -> "Medium" to extendedColors.amber
        else -> "Low" to extendedColors.cyan
    }

    val cardAlpha by animateFloatAsState(
        targetValue = if (task.isCompleted) 0.55f else 1f,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "taskCardAlpha"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .alpha(cardAlpha)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = M3Success)
            ) { onToggle() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = M3SurfaceContainer),
        border = null,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(13.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Google Tasks circular animated checkmark
                GoogleTasksCheckbox(
                    checked = task.isCompleted,
                    onCheckedChange = onToggle,
                    checkedColor = M3Success,
                    uncheckedBorderColor = M3TextTertiary
                )

                Column {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.Medium,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                        color = if (task.isCompleted) M3TextTertiary else M3TextPrimary,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = scheduledString,
                        style = MaterialTheme.typography.labelSmall,
                        color = M3TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            // Priority Badge on the right
            Surface(
                shape = CircleShape,
                color = M3SurfaceContainerHighest
            ) {
                Text(
                    text = priorityLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = priorityColor,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}
