package com.habitlane.app.ui.screens.focus

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.ui.theme.AmberGold
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.ElectricIndigo
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.SoftButterCard
import com.habitlane.app.ui.theme.SoftLavenderCard
import com.habitlane.app.ui.theme.SoftMintCard
import com.habitlane.app.ui.theme.SoftMintText
import com.habitlane.app.ui.theme.SoftPeachAccent
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald
import com.habitlane.app.ui.theme.WarmSunsetOrange

@Composable
fun FocusScreen(
    viewModel: FocusViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val extendedColors = HabitLaneTheme.extendedColors
    var showTimerSettingsSheet by remember { mutableStateOf(false) }

    val activeAccentColor = when (uiState.currentMode) {
        FocusMode.FOCUS -> SoftPeachAccent
        FocusMode.SHORT_BREAK -> VividEmerald
        FocusMode.LONG_BREAK -> ElectricIndigo
    }

    val animatedAccentColor by animateColorAsState(
        targetValue = activeAccentColor,
        animationSpec = tween(durationMillis = 350),
        label = "accentColor"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = extendedColors.canvas
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 120.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Editorial Header + Settings Gear Icon + Centered Mode Title
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Focus",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 30.sp,
                                letterSpacing = (-0.8).sp
                            ),
                            color = extendedColors.textPrimary
                        )

                        Surface(
                            shape = CircleShape,
                            color = extendedColors.surface,
                            border = BorderStroke(0.8.dp, extendedColors.divider),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { showTimerSettingsSheet = true }
                                .testTag("timer_settings_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Timer Settings",
                                    tint = WarmSunsetOrange,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${uiState.focusDurationMinutes}/${uiState.shortBreakDurationMinutes}/${uiState.longBreakDurationMinutes}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = extendedColors.textPrimary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = when (uiState.currentMode) {
                                FocusMode.FOCUS -> "Deep Work Sprint"
                                FocusMode.SHORT_BREAK -> "Mindful Recharge"
                                FocusMode.LONG_BREAK -> "Extended Recovery"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = extendedColors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${uiState.completedSessionsToday} of ${uiState.targetSessions} cycles completed today",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedSlate
                        )
                    }
                }
            }

            // Pure White 30dp Rounded Timer Card with Glowing Ring & Transport Buttons
            item {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = extendedColors.surface,
                    border = BorderStroke(0.8.dp, extendedColors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 26.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(240.dp)
                                .clip(CircleShape)
                                .clickable { showTimerSettingsSheet = true }
                                .padding(8.dp)
                                .testTag("timer_ring_clickable"),
                            contentAlignment = Alignment.Center
                        ) {
                            val animatedProgress by animateFloatAsState(
                                targetValue = uiState.progress,
                                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
                                label = "timerProgress"
                            )

                            val trackRingColor = extendedColors.pillBackground

                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 14.dp.toPx()
                                val diameter = size.minDimension - strokeWidth
                                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                                val arcSize = Size(diameter, diameter)

                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            animatedAccentColor.copy(alpha = 0.14f),
                                            Color.Transparent
                                        )
                                    ),
                                    radius = diameter / 2f
                                )

                                drawArc(
                                    color = trackRingColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )

                                val sweep = animatedProgress * 360f
                                if (sweep > 0f) {
                                    drawArc(
                                        brush = Brush.sweepGradient(
                                            listOf(
                                                animatedAccentColor.copy(alpha = 0.65f),
                                                animatedAccentColor
                                            )
                                        ),
                                        startAngle = -90f,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = uiState.formattedTime,
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 46.sp,
                                        letterSpacing = (-1).sp
                                    ),
                                    color = extendedColors.textPrimary
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (uiState.isRunning) "In Focus Flow" else "Tap to Adjust Duration",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextMutedSlate
                                    )
                                    if (!uiState.isRunning) {
                                        Icon(
                                            imageVector = Icons.Default.Tune,
                                            contentDescription = null,
                                            tint = WarmSunsetOrange,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Circular Transport Controls (Reset | Deep Ink Play/Pause | Skip)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = extendedColors.pillBackground
                            ) {
                                IconButton(
                                    onClick = { viewModel.reset() },
                                    modifier = Modifier.size(50.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Reset",
                                        tint = extendedColors.textPrimary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(24.dp))

                            Button(
                                onClick = { viewModel.toggleStartPause() },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DeepInk,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .size(68.dp)
                                    .shadow(elevation = 8.dp, shape = CircleShape),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (uiState.isRunning) "Pause" else "Start",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(24.dp))

                            Surface(
                                shape = CircleShape,
                                color = extendedColors.pillBackground
                            ) {
                                IconButton(
                                    onClick = { viewModel.skip() },
                                    modifier = Modifier.size(50.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SkipNext,
                                        contentDescription = "Skip Cycle",
                                        tint = extendedColors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Mode Icon Strip Card reflecting custom durations
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = extendedColors.surface,
                    border = BorderStroke(0.8.dp, extendedColors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val modes = listOf(
                            Triple(FocusMode.FOCUS, "${uiState.focusDurationMinutes}m Sprint", Icons.Default.Bolt),
                            Triple(FocusMode.SHORT_BREAK, "${uiState.shortBreakDurationMinutes}m Break", Icons.Default.Coffee),
                            Triple(FocusMode.LONG_BREAK, "${uiState.longBreakDurationMinutes}m Rest", Icons.Default.SelfImprovement)
                        )
                        modes.forEach { (mode, label, icon) ->
                            val isSelected = uiState.currentMode == mode
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) animatedAccentColor.copy(alpha = 0.14f) else Color.Transparent)
                                    .clickable { viewModel.selectMode(mode) }
                                    .padding(horizontal = 18.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (isSelected) animatedAccentColor else TextMutedSlate,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) animatedAccentColor else TextMutedSlate,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Pastel Bento Summary Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp),
                        color = SoftMintCard
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = SoftMintText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${uiState.totalFocusMinutesToday}m",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = extendedColors.textPrimary
                            )
                            Text(
                                text = "Focus Today",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMutedSlate,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp),
                        color = SoftLavenderCard
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = ElectricIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${uiState.completedSessionsToday}/${uiState.targetSessions}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = extendedColors.textPrimary
                            )
                            Text(
                                text = "Cycles Done",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMutedSlate,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp),
                        color = SoftButterCard
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${uiState.dayStreak}d",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = extendedColors.textPrimary
                            )
                            Text(
                                text = "Streak",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMutedSlate,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        if (showTimerSettingsSheet) {
            TimerSettingsSheet(
                initialFocusMinutes = uiState.focusDurationMinutes,
                initialShortBreakMinutes = uiState.shortBreakDurationMinutes,
                initialLongBreakMinutes = uiState.longBreakDurationMinutes,
                onDismiss = { showTimerSettingsSheet = false },
                onSave = { focusMins, shortMins, longMins ->
                    viewModel.updateTimerDurations(focusMins, shortMins, longMins)
                    showTimerSettingsSheet = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TimerSettingsSheet(
    initialFocusMinutes: Int,
    initialShortBreakMinutes: Int,
    initialLongBreakMinutes: Int,
    onDismiss: () -> Unit,
    onSave: (focusMinutes: Int, shortBreakMinutes: Int, longBreakMinutes: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = HabitLaneTheme.extendedColors

    var selectedFocus by remember { mutableIntStateOf(initialFocusMinutes) }
    var customFocusText by remember { mutableStateOf(initialFocusMinutes.toString()) }
    var selectedShortBreak by remember { mutableIntStateOf(initialShortBreakMinutes) }
    var selectedLongBreak by remember { mutableIntStateOf(initialLongBreakMinutes) }

    val focusPresets = listOf(15, 25, 45, 50, 60, 90)
    val shortBreakPresets = listOf(3, 5, 10)
    val longBreakPresets = listOf(15, 20, 30)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extendedColors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Timer Settings",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    ),
                    color = extendedColors.textPrimary
                )
                Text(
                    text = "Customize your Pomodoro sprint & recovery intervals",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedSlate
                )
            }

            // 1. Focus Duration Presets: [15m] [25m] [45m] [50m] [60m] [90m] + Custom Minute Input
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Focus Duration",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = extendedColors.textPrimary
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    focusPresets.forEach { mins ->
                        val isSelected = selectedFocus == mins
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) WarmSunsetOrange else extendedColors.pillBackground,
                            border = BorderStroke(
                                0.8.dp,
                                if (isSelected) WarmSunsetOrange else extendedColors.divider
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    selectedFocus = mins
                                    customFocusText = mins.toString()
                                }
                        ) {
                            Text(
                                text = "${mins}m",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else extendedColors.textPrimary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = customFocusText,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(3)
                        customFocusText = digits
                        digits.toIntOrNull()?.let { parsed ->
                            if (parsed in 1..240) {
                                selectedFocus = parsed
                            }
                        }
                    },
                    label = { Text("Custom Focus Minutes (1–240m)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WarmSunsetOrange,
                        unfocusedBorderColor = extendedColors.divider,
                        focusedLabelColor = WarmSunsetOrange
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_focus_minutes_input")
                )
            }

            // 2. Short Break Duration: [3m] [5m] [10m]
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Short Break Duration",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = extendedColors.textPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    shortBreakPresets.forEach { mins ->
                        val isSelected = selectedShortBreak == mins
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) VividEmerald else extendedColors.pillBackground,
                            border = BorderStroke(
                                0.8.dp,
                                if (isSelected) VividEmerald else extendedColors.divider
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable { selectedShortBreak = mins }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            ) {
                                Text(
                                    text = "${mins}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else extendedColors.textPrimary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // 3. Long Break Duration: [15m] [20m] [30m]
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Long Break Duration",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = extendedColors.textPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    longBreakPresets.forEach { mins ->
                        val isSelected = selectedLongBreak == mins
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) ElectricIndigo else extendedColors.pillBackground,
                            border = BorderStroke(
                                0.8.dp,
                                if (isSelected) ElectricIndigo else extendedColors.divider
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable { selectedLongBreak = mins }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            ) {
                                Text(
                                    text = "${mins}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else extendedColors.textPrimary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val finalFocus = customFocusText.toIntOrNull()?.coerceIn(1, 240) ?: selectedFocus
                    onSave(finalFocus, selectedShortBreak, selectedLongBreak)
                },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WarmSunsetOrange,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_timer_settings_button")
            ) {
                Text(
                    text = "Save Timer Intervals",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
