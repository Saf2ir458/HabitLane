package com.habitlane.app.ui.screens.routines

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.data.local.entity.RoutineStep
import com.habitlane.app.ui.components.GoogleTasksCheckbox
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.SectionHeaderStyle
import com.habitlane.app.ui.theme.SoftCrimson
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald
import com.habitlane.app.ui.theme.WarmSunsetOrange
import com.habitlane.app.ui.util.SoundManager

@Composable
fun RoutineDetailScreen(
    routineId: Long,
    routineTitle: String,
    accentColorHex: String = "#FF6B2B",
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
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.livePlayer.celebrationMessage) {
        uiState.livePlayer.celebrationMessage?.let { msg ->
            soundManager.playCompleteChime()
            snackbarHostState.showSnackbar(msg)
            viewModel.clearCelebrationMessage()
        }
    }

    val durationOptions = remember { listOf(2, 5, 10, 15, 30) }
    var newStepTitle by remember { mutableStateOf("") }
    var selectedDuration by remember { mutableIntStateOf(5) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = extendedColors.surface,
            title = {
                Text(
                    text = "Delete Routine?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = extendedColors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete '${uiState.routineTitle}' and all of its steps? This cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteRoutine(onDeleted = onBackClick)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SoftCrimson)
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = extendedColors.textSecondary)
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = extendedColors.canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = extendedColors.surface,
                border = BorderStroke(0.5.dp, extendedColors.divider)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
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
                                tint = extendedColors.textPrimary
                            )
                        }
                        Column {
                            Text(
                                text = routineTitle.ifBlank { uiState.routineTitle },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = extendedColors.textPrimary
                            )
                            Text(
                                text = if (uiState.livePlayer.isActive) "Live Guided Player Active" else "Routine Steps & Flow",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.livePlayer.isActive) WarmSunsetOrange else extendedColors.textSecondary,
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
                                tint = extendedColors.textSecondary
                            )
                        }
                        IconButton(
                            onClick = { showDeleteDialog = true }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Routine",
                                tint = SoftCrimson
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (!uiState.livePlayer.isActive) {
                Surface(
                    color = extendedColors.surface,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    border = BorderStroke(0.8.dp, extendedColors.divider),
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .imePadding()
                            .navigationBarsPadding()
                            .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 26.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "ADD A NEW STEP",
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
                                        color = extendedColors.textTertiary,
                                        fontSize = 13.sp
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = extendedColors.textPrimary,
                                    unfocusedTextColor = extendedColors.textPrimary,
                                    focusedBorderColor = WarmSunsetOrange,
                                    unfocusedBorderColor = extendedColors.divider,
                                    focusedContainerColor = extendedColors.pillBackground,
                                    unfocusedContainerColor = extendedColors.pillBackground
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
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WarmSunsetOrange,
                                    contentColor = Color.White,
                                    disabledContainerColor = extendedColors.pillBackground
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add Step", tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add", fontWeight = FontWeight.Bold, color = Color.White)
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
                                color = extendedColors.textSecondary
                            )
                            durationOptions.forEach { duration ->
                                val isSelected = selectedDuration == duration
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) WarmSunsetOrange else extendedColors.pillBackground,
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (isSelected) WarmSunsetOrange else extendedColors.divider
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { selectedDuration = duration }
                                ) {
                                    Text(
                                        text = "${duration}m",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else extendedColors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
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
            // Interactive Live Routine Player Card (when active)
            if (uiState.livePlayer.isActive && uiState.steps.isNotEmpty()) {
                item(key = "live_routine_player") {
                    val currentIdx = uiState.livePlayer.currentStepIndex.coerceIn(0, uiState.steps.lastIndex)
                    val activeStep = uiState.steps[currentIdx]
                    val nextStep = uiState.steps.getOrNull(currentIdx + 1)

                    LiveRoutinePlayerCard(
                        playerState = uiState.livePlayer,
                        activeStep = activeStep,
                        stepNumber = currentIdx + 1,
                        totalSteps = uiState.steps.size,
                        nextStepTitle = nextStep?.title,
                        onTogglePlayPause = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleLivePauseResume()
                        },
                        onAddOneMinute = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.addOneMinuteToCurrentStep()
                        },
                        onCompleteAndNext = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            soundManager.playCheckClick()
                            viewModel.completeCurrentLiveStepAndAdvance()
                        },
                        onSkipStep = {
                            viewModel.skipCurrentLiveStep()
                        },
                        onExitLiveMode = {
                            viewModel.stopLiveRoutine()
                        }
                    )
                }
            }

            // Progress Summary Card + Start Live Routine CTA
            item(key = "progress_summary") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = extendedColors.surface,
                    border = BorderStroke(0.5.dp, extendedColors.divider)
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
                                    color = extendedColors.textPrimary
                                )
                                Text(
                                    text = "Total estimated time: ${uiState.totalDurationMinutes} min • +40 XP full flow",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extendedColors.textSecondary
                                )
                            }

                            val animatedPercentage by animateFloatAsState(
                                targetValue = uiState.completionPercentage * 100f,
                                animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
                                label = "percentage"
                            )

                            Surface(
                                shape = CircleShape,
                                color = extendedColors.pillBackground,
                                border = BorderStroke(0.5.dp, extendedColors.divider)
                            ) {
                                Text(
                                    text = "${animatedPercentage.toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = extendedColors.textPrimary,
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
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = WarmSunsetOrange,
                            trackColor = extendedColors.pillBackground,
                            strokeCap = StrokeCap.Round
                        )

                        // Start Guided Live Routine Button
                        AnimatedVisibility(
                            visible = !uiState.livePlayer.isActive && uiState.steps.isNotEmpty(),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.startLiveRoutine()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WarmSunsetOrange,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Start Guided Live Routine (+40 XP)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                            }
                        }
                    }
                }
            }

            // Steps List Header
            item(key = "steps_header") {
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
                item(key = "steps_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No steps added yet. Add one below!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extendedColors.textSecondary
                        )
                    }
                }
            }

            // Steps List items
            itemsIndexed(
                items = uiState.steps,
                key = { _, step -> step.id },
                contentType = { _, _ -> "routine_step" }
            ) { index, step ->
                val isCurrentLiveStep = uiState.livePlayer.isActive && uiState.livePlayer.currentStepIndex == index
                RoutineStepItem(
                    step = step,
                    isHighlighted = isCurrentLiveStep,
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
private fun LiveRoutinePlayerCard(
    playerState: LivePlayerState,
    activeStep: RoutineStep,
    stepNumber: Int,
    totalSteps: Int,
    nextStepTitle: String?,
    onTogglePlayPause: () -> Unit,
    onAddOneMinute: () -> Unit,
    onCompleteAndNext: () -> Unit,
    onSkipStep: () -> Unit,
    onExitLiveMode: () -> Unit
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val animatedRing by animateFloatAsState(
        targetValue = playerState.progress,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "liveStepRing"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = extendedColors.surface,
        border = BorderStroke(1.dp, WarmSunsetOrange.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar inside card: Step badge + Exit button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = WarmSunsetOrange.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "LIVE STEP $stepNumber OF $totalSteps",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = WarmSunsetOrange,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "Exit Player",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = TextMutedSlate,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onExitLiveMode() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Active Step Title
            Text(
                text = activeStep.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = extendedColors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Circular Countdown Ring
            Box(
                modifier = Modifier.size(164.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = extendedColors.pillBackground
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 8.dp.toPx()
                    drawCircle(
                        color = trackColor,
                        style = Stroke(width = strokePx)
                    )
                    drawArc(
                        color = WarmSunsetOrange,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedRing.coerceIn(0.02f, 1f),
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = playerState.formattedTime,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            letterSpacing = (-1).sp
                        ),
                        color = extendedColors.textPrimary
                    )
                    Text(
                        text = if (playerState.isRunning) "IN FLOW" else "PAUSED",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (playerState.isRunning) VividEmerald else TextMutedSlate,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp
                    )
                }
            }

            if (nextStepTitle != null) {
                Text(
                    text = "Up next: $nextStepTitle",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedSlate,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Controls Row: [+1m] [Play/Pause] [Skip]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onAddOneMinute,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.5.dp, extendedColors.divider),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+1m", color = extendedColors.textPrimary, fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = onTogglePlayPause,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.5.dp, extendedColors.divider),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (playerState.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play or Pause",
                        tint = extendedColors.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (playerState.isRunning) "Pause" else "Resume",
                        color = extendedColors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = onSkipStep,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.5.dp, extendedColors.divider),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Skip",
                        tint = TextMutedSlate,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Skip", color = TextMutedSlate, fontWeight = FontWeight.Medium)
                }
            }

            // Primary Action: Complete Step & Next (+10 XP)
            Button(
                onClick = onCompleteAndNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VividEmerald,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (stepNumber < totalSteps) "Complete Step & Next (+10 XP)" else "Finish Routine (+40 XP)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun RoutineStepItem(
    step: RoutineStep,
    isHighlighted: Boolean = false,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val extendedColors = HabitLaneTheme.extendedColors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isHighlighted) WarmSunsetOrange.copy(alpha = 0.08f) else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = VividEmerald)
            ) { onToggle() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            GoogleTasksCheckbox(
                checked = step.isCompleted,
                onCheckedChange = onToggle,
                checkedColor = VividEmerald
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = when {
                        step.isCompleted -> extendedColors.textSecondary
                        isHighlighted -> WarmSunsetOrange
                        else -> extendedColors.textPrimary
                    },
                    textDecoration = if (step.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (isHighlighted) WarmSunsetOrange.copy(alpha = 0.16f) else extendedColors.pillBackground
            ) {
                Text(
                    text = "${step.durationMinutes}m",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isHighlighted) WarmSunsetOrange else extendedColors.textSecondary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Delete Step",
                    tint = extendedColors.textTertiary,
                    modifier = Modifier.size(15.dp)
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
