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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.ui.theme.AmberGold
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.SoftButterPill
import com.habitlane.app.ui.theme.SoftButterText
import com.habitlane.app.ui.theme.SoftMintPill
import com.habitlane.app.ui.theme.SoftMintText
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald
import com.habitlane.app.ui.theme.WarmSunsetOrange
import com.habitlane.app.ui.util.FocusSoundscape
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FocusScreen(
    viewModel: FocusViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val extendedColors = HabitLaneTheme.extendedColors
    var showTimerSettingsSheet by remember { mutableStateOf(false) }

    val activeAccentColor = when (uiState.currentMode) {
        FocusMode.FOCUS -> WarmSunsetOrange
        FocusMode.SHORT_BREAK -> VividEmerald
        FocusMode.LONG_BREAK -> AmberGold
    }

    val animatedAccentColor by animateColorAsState(
        targetValue = activeAccentColor,
        animationSpec = tween(durationMillis = 250),
        label = "accentColor"
    )

    val timeWindowText = remember(uiState.focusDurationMinutes, uiState.currentMode) {
        val now = LocalTime.now()
        val end = now.plusMinutes(
            when (uiState.currentMode) {
                FocusMode.FOCUS -> uiState.focusDurationMinutes.toLong()
                FocusMode.SHORT_BREAK -> uiState.shortBreakDurationMinutes.toLong()
                FocusMode.LONG_BREAK -> uiState.longBreakDurationMinutes.toLong()
            }
        )
        val fmt = DateTimeFormatter.ofPattern("HH:mm")
        "${now.format(fmt)} - ${end.format(fmt)}"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 116.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Header + Settings Pill + Soundscape Pill Bar (Reference image_82809af6.png left)
            item(key = "focus_header") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                    fontWeight = FontWeight.ExtraBold,
                                    color = extendedColors.textPrimary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // Offline Procedural Soundscape Bar (Exact match to [ ılı 🎵 Groove Tunes  ✕ ] in image_82809af6.png)
                    Surface(
                        shape = CircleShape,
                        color = extendedColors.surface,
                        border = BorderStroke(0.8.dp, extendedColors.divider),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .clickable { viewModel.cycleSoundscape() }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (uiState.soundscape != FocusSoundscape.OFF) {
                                                SoftButterPill
                                            } else {
                                                extendedColors.pillBackground
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (uiState.soundscape != FocusSoundscape.OFF) {
                                            Icons.Default.GraphicEq
                                        } else {
                                            Icons.Default.VolumeOff
                                        },
                                        contentDescription = "Soundscape",
                                        tint = if (uiState.soundscape != FocusSoundscape.OFF) {
                                            WarmSunsetOrange
                                        } else {
                                            TextMutedSlate
                                        },
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = null,
                                        tint = extendedColors.textPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "${uiState.soundscape.label} • ${uiState.soundscape.subtitle}",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        ),
                                        color = extendedColors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(extendedColors.pillBackground)
                                    .clickable {
                                        if (uiState.soundscape != FocusSoundscape.OFF) {
                                            viewModel.setSoundscape(FocusSoundscape.OFF)
                                        } else {
                                            viewModel.setSoundscape(FocusSoundscape.BROWN_NOISE)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (uiState.soundscape != FocusSoundscape.OFF) {
                                        Icons.Default.Close
                                    } else {
                                        Icons.Default.MusicNote
                                    },
                                    contentDescription = "Toggle Soundscape",
                                    tint = TextMutedSlate,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    // Active Task Title + Time Window (Exact match to "Social Media Design / 13:15 - 13:45" in image_82809af6.png)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = uiState.linkedTask?.title ?: when (uiState.currentMode) {
                                FocusMode.FOCUS -> "Deep Work Sprint"
                                FocusMode.SHORT_BREAK -> "Mindful Recharge"
                                FocusMode.LONG_BREAK -> "Extended Recovery"
                            },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                letterSpacing = (-0.4).sp
                            ),
                            color = extendedColors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$timeWindowText • ${uiState.completedSessionsToday}/${uiState.targetSessions} sessions",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = TextMutedSlate
                        )
                    }
                }
            }

            // 2. Signature White Card with Concentric Warm Sunset Orange Dial & Deep Charcoal Core (image_82809af6.png)
            item(key = "focus_dial_card") {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = extendedColors.surface,
                    border = BorderStroke(0.8.dp, extendedColors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 26.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(22.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(236.dp)
                                .clip(CircleShape)
                                .clickable { showTimerSettingsSheet = true }
                                .testTag("timer_ring_clickable"),
                            contentAlignment = Alignment.Center
                        ) {
                            val animatedProgress by animateFloatAsState(
                                targetValue = uiState.progress,
                                animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
                                label = "timerProgress"
                            )

                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val outerRadius = size.minDimension / 2f - 4.dp.toPx()
                                val midRadius = outerRadius - 15.dp.toPx()
                                val innerCoreRadius = midRadius - 18.dp.toPx()

                                // Outer Soft Peach/Orange Ring (image_82809af6.png)
                                drawCircle(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            animatedAccentColor.copy(alpha = 0.25f),
                                            animatedAccentColor.copy(alpha = 0.45f)
                                        )
                                    ),
                                    radius = outerRadius,
                                    center = center
                                )

                                // Middle Warm Sunset Orange Ring
                                drawCircle(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            animatedAccentColor.copy(alpha = 0.42f),
                                            animatedAccentColor.copy(alpha = 0.68f)
                                        )
                                    ),
                                    radius = midRadius,
                                    center = center
                                )

                                // Precision Radial Tick Marks around the Middle Ring
                                val tickCount = 60
                                val tickInner = innerCoreRadius + 4.dp.toPx()
                                val tickOuter = midRadius - 4.dp.toPx()
                                for (i in 0 until tickCount) {
                                    val angleRad = Math.toRadians((i * 6.0) - 90.0)
                                    val isPassed = (i.toFloat() / tickCount.toFloat()) <= animatedProgress
                                    val startPt = Offset(
                                        center.x + (tickInner * cos(angleRad)).toFloat(),
                                        center.y + (tickInner * sin(angleRad)).toFloat()
                                    )
                                    val endPt = Offset(
                                        center.x + (tickOuter * cos(angleRad)).toFloat(),
                                        center.y + (tickOuter * sin(angleRad)).toFloat()
                                    )
                                    drawLine(
                                        color = if (isPassed) Color.White.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.32f),
                                        start = startPt,
                                        end = endPt,
                                        strokeWidth = if (i % 5 == 0) 2.dp.toPx() else 1.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }

                                // Active Progress Arc along the outer perimeter
                                val arcStroke = 6.dp.toPx()
                                val arcDiameter = (outerRadius - arcStroke / 2f) * 2f
                                val arcTopLeft = Offset(center.x - arcDiameter / 2f, center.y - arcDiameter / 2f)
                                val sweep = (animatedProgress * 360f).coerceAtLeast(if (uiState.isRunning) 6f else 0f)
                                if (sweep > 0f) {
                                    drawArc(
                                        color = animatedAccentColor,
                                        startAngle = -90f,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        topLeft = arcTopLeft,
                                        size = Size(arcDiameter, arcDiameter),
                                        style = Stroke(width = arcStroke, cap = StrokeCap.Round)
                                    )
                                }

                                // Deep Charcoal Inner Core (#14171E) with Subtle Bottom Glow
                                drawCircle(
                                    color = Color(0xFF14171E),
                                    radius = innerCoreRadius,
                                    center = center
                                )
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            animatedAccentColor.copy(alpha = 0.45f),
                                            Color.Transparent
                                        ),
                                        center = Offset(center.x, center.y + innerCoreRadius * 0.78f),
                                        radius = innerCoreRadius * 0.85f
                                    ),
                                    radius = innerCoreRadius,
                                    center = center
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = uiState.formattedTime.replace(":", "."),
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 36.sp,
                                        letterSpacing = (-1).sp
                                    ),
                                    color = Color(0xFFECEDF2)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (uiState.isRunning) "In Focus" else "Start",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = Color(0xFF98A0B0)
                                )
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
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Reset",
                                        tint = extendedColors.textPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(24.dp))

                            Button(
                                onClick = { viewModel.toggleStartPause() },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFE6E8EF),
                                    contentColor = Color(0xFF14171E)
                                ),
                                modifier = Modifier
                                    .size(64.dp)
                                    .shadow(elevation = 8.dp, shape = CircleShape),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (uiState.isRunning) "Pause" else "Start",
                                    tint = Color(0xFF14171E),
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(24.dp))

                            Surface(
                                shape = CircleShape,
                                color = extendedColors.pillBackground
                            ) {
                                IconButton(
                                    onClick = { viewModel.skip() },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SkipNext,
                                        contentDescription = "Skip Cycle",
                                        tint = extendedColors.textPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2B. Video-Reference Live Digital Ledger + Vertical Liquid Fill + "TODAY · DAY FILL" Stack (Video 00:00-00:01 & 00:12-00:13)
            item(key = "video_live_ledger_and_day_fill") {
                val animatedFillProgress by animateFloatAsState(
                    targetValue = uiState.progress.coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
                    label = "liquidFillProgress"
                )
                val activeTaskTitle = uiState.linkedTask?.title ?: "Deep Work Sprint"
                val activeTaskDuration = uiState.linkedTask?.durationMinutes ?: uiState.focusDurationMinutes

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top Digital Readout Card with Vertical Amber Liquid Fill Bar (Video 00:00)
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = extendedColors.surface,
                        border = BorderStroke(0.8.dp, extendedColors.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = uiState.formattedDigitalLedgerTime,
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 46.sp,
                                        letterSpacing = (-1.5).sp
                                    ),
                                    color = extendedColors.textPrimary
                                )

                                // Horizontal Segmented Amber Progress Bar
                                Row(
                                    modifier = Modifier.fillMaxWidth(0.88f),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val segments = 8
                                    for (idx in 0 until segments) {
                                        val segThreshold = (idx + 1).toFloat() / segments.toFloat()
                                        val isLit = animatedFillProgress >= (idx.toFloat() / segments.toFloat()) &&
                                            (uiState.isRunning || animatedFillProgress > 0f)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(4.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (animatedFillProgress >= segThreshold) WarmSunsetOrange
                                                    else if (isLit) AmberGold
                                                    else extendedColors.pillBackground
                                                )
                                        )
                                    }
                                }

                                Text(
                                    text = if (uiState.isRunning) {
                                        "REMAINING · LIVE (${uiState.focusDurationMinutes}M TIMER)"
                                    } else {
                                        "READY · ${uiState.focusDurationMinutes}M TARGET"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp,
                                        letterSpacing = 1.sp
                                    ),
                                    color = TextMutedSlate
                                )
                            }

                            // Vertical Liquid Fill Column
                            Box(
                                modifier = Modifier
                                    .width(34.dp)
                                    .height(94.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF282D39)),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                val fillFraction = if (uiState.isRunning) {
                                    animatedFillProgress.coerceAtLeast(0.18f)
                                } else {
                                    animatedFillProgress.coerceAtLeast(0.12f)
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height((94f * fillFraction).dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(AmberGold, WarmSunsetOrange)
                                            )
                                        )
                                )
                            }
                        }
                    }

                    // Active Task Pill Row (Video 00:00: "● Northwind Web App   $95/hr · today 2h 30m")
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = extendedColors.surface,
                        border = BorderStroke(0.8.dp, extendedColors.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(WarmSunsetOrange)
                                )
                                Text(
                                    text = activeTaskTitle,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = extendedColors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${activeTaskDuration}m task · today ${uiState.totalFocusMinutesToday}m",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp
                                ),
                                color = TextMutedSlate
                            )
                        }
                    }

                    // "TODAY · DAY FILL" Visual Block Stack + One-Tap Start/Stop Deck (Video 00:00-00:01)
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = extendedColors.surface,
                        border = BorderStroke(0.8.dp, extendedColors.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "TODAY · DAY FILL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp
                                ),
                                color = TextMutedSlate
                            )

                            // Secondary Task Preview Block (Deep Slate)
                            val secondaryTask = uiState.activeTasks.firstOrNull { it.id != uiState.linkedTask?.id }
                            if (secondaryTask != null) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFF252A36),
                                    border = BorderStroke(1.dp, Color(0xFF2C323F)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { viewModel.selectTask(secondaryTask, autoStart = true) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${secondaryTask.title} · ${secondaryTask.durationMinutes}m",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp
                                            ),
                                            color = extendedColors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "Tap to start ${secondaryTask.durationMinutes}m",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp
                                            ),
                                            color = WarmSunsetOrange
                                        )
                                    }
                                }
                            }

                            // Active Task Glowing Amber-Orange Block with Top Pill Handle (Video 00:00)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFF2B2E36), WarmSunsetOrange)
                                        )
                                    )
                                    .clickable { viewModel.toggleStartPause() }
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .width(42.dp)
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.78f))
                                )

                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$activeTaskTitle · ${uiState.formattedTime}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${uiState.focusDurationMinutes}m timer",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        ),
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }

                            // Tactile One-Tap Start / Stop Session Card (Video 00:00 - 00:01)
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = extendedColors.pillBackground,
                                border = BorderStroke(0.8.dp, extendedColors.divider),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { viewModel.toggleStartPause() }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp, horizontal = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(
                                                if (uiState.isRunning) WarmSunsetOrange
                                                else WarmSunsetOrange.copy(alpha = 0.22f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (uiState.isRunning) {
                                            Box(
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(Color.White)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "Start Session",
                                                tint = WarmSunsetOrange,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = if (uiState.isRunning) "Stop" else "Start",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 17.sp
                                        ),
                                        color = extendedColors.textPrimary
                                    )

                                    Text(
                                        text = if (uiState.isRunning) {
                                            "TAP TO PAUSE SESSION · ${uiState.formattedTime} LEFT"
                                        } else {
                                            "TAP TO START ${uiState.focusDurationMinutes}M SESSION · $activeTaskTitle"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = TextMutedSlate,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. 4-Action Pill Dock (Exact match to [Strict Mode | Timer Mode | Intervals | White Noise] in image_82809af6.png)
            item(key = "focus_quick_controls") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = extendedColors.surface,
                    border = BorderStroke(0.8.dp, extendedColors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FocusQuickActionItem(
                            icon = Icons.Default.GraphicEq,
                            label = if (uiState.strictMode) "Strict On" else "Strict Mode",
                            isActive = uiState.strictMode,
                            onClick = { viewModel.toggleStrictMode() }
                        )
                        FocusQuickActionItem(
                            icon = Icons.Default.HourglassBottom,
                            label = when (uiState.currentMode) {
                                FocusMode.FOCUS -> "${uiState.focusDurationMinutes}m Sprint"
                                FocusMode.SHORT_BREAK -> "${uiState.shortBreakDurationMinutes}m Break"
                                FocusMode.LONG_BREAK -> "${uiState.longBreakDurationMinutes}m Rest"
                            },
                            isActive = true,
                            onClick = {
                                val next = when (uiState.currentMode) {
                                    FocusMode.FOCUS -> FocusMode.SHORT_BREAK
                                    FocusMode.SHORT_BREAK -> FocusMode.LONG_BREAK
                                    FocusMode.LONG_BREAK -> FocusMode.FOCUS
                                }
                                viewModel.selectMode(next)
                            }
                        )
                        FocusQuickActionItem(
                            icon = Icons.Default.Tune,
                            label = "Intervals",
                            isActive = false,
                            onClick = { showTimerSettingsSheet = true }
                        )
                        FocusQuickActionItem(
                            icon = Icons.Default.MusicNote,
                            label = uiState.soundscape.label,
                            isActive = uiState.soundscape != FocusSoundscape.OFF,
                            onClick = { viewModel.cycleSoundscape() }
                        )
                    }
                }
            }

            // 4. "Recent Tasks" Section with Dark Play Buttons (Exact match to bottom of image_82809af6.png left & middle)
            item(key = "recent_tasks_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Active Tasks",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = extendedColors.textPrimary
                    )
                    Text(
                        text = "${uiState.totalFocusMinutesToday}m focused today",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = WarmSunsetOrange
                    )
                }
            }

            if (uiState.activeTasks.isEmpty()) {
                item(key = "no_active_tasks") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = extendedColors.surface,
                        border = BorderStroke(0.8.dp, extendedColors.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(SoftMintPill),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = SoftMintText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "All tasks completed!",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = extendedColors.textPrimary
                                    )
                                    Text(
                                        text = "Start a free-flow Pomodoro sprint anytime",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMutedSlate,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                items(
                    items = uiState.activeTasks.take(5),
                    key = { "focus_task_${it.id}" }
                ) { task ->
                    val isLinked = uiState.linkedTask?.id == task.id
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = extendedColors.surface,
                        border = BorderStroke(
                            width = if (isLinked) 1.4.dp else 0.8.dp,
                            color = if (isLinked) WarmSunsetOrange else extendedColors.divider
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { viewModel.selectTask(task, autoStart = false) }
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
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(if (isLinked) SoftButterPill else extendedColors.pillBackground),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isLinked) Icons.Default.Bolt else Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = if (isLinked) WarmSunsetOrange else extendedColors.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ),
                                        color = extendedColors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "⏱ ${task.durationMinutes} mins • ${if (isLinked) "Linked to Timer" else "Tap ▶ to focus"}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 12.sp,
                                            color = if (isLinked) WarmSunsetOrange else TextMutedSlate
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isLinked) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(SoftMintPill)
                                            .clickable { viewModel.completeLinkedTask() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Mark Task Done",
                                            tint = SoftMintText,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (isLinked && uiState.isRunning) WarmSunsetOrange else Color(0xFF282D39))
                                        .clickable {
                                            if (isLinked && uiState.isRunning) {
                                                viewModel.pause()
                                            } else {
                                                viewModel.selectTask(task, autoStart = true)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isLinked && uiState.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Focus on Task",
                                        tint = if (isLinked && uiState.isRunning) Color(0xFF14171E) else extendedColors.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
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
                targetSessions = uiState.targetSessions,
                strictMode = uiState.strictMode,
                onToggleStrictMode = { viewModel.toggleStrictMode() },
                onDismiss = { showTimerSettingsSheet = false },
                onSave = { focusMins, shortMins, longMins ->
                    viewModel.updateTimerDurations(focusMins, shortMins, longMins)
                    showTimerSettingsSheet = false
                }
            )
        }
    }
}

@Composable
private fun FocusQuickActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val extendedColors = HabitLaneTheme.extendedColors
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive) WarmSunsetOrange else extendedColors.textPrimary,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp
            ),
            color = if (isActive) WarmSunsetOrange else TextMutedSlate,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TimerSettingsSheet(
    initialFocusMinutes: Int,
    initialShortBreakMinutes: Int,
    initialLongBreakMinutes: Int,
    targetSessions: Int,
    strictMode: Boolean,
    onToggleStrictMode: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (focusMinutes: Int, shortBreakMinutes: Int, longBreakMinutes: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = HabitLaneTheme.extendedColors

    var selectedFocus by remember { mutableIntStateOf(initialFocusMinutes) }
    var customFocusText by remember { mutableStateOf(initialFocusMinutes.toString()) }
    var selectedShortBreak by remember { mutableIntStateOf(initialShortBreakMinutes) }
    var selectedLongBreak by remember { mutableIntStateOf(initialLongBreakMinutes) }
    var alwaysOnDisplay by remember { mutableStateOf(true) }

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Timer Settings",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp
                ),
                color = extendedColors.textPrimary
            )

            // 3-Column Big Number Display Card (Exact match to [25 | 5 | 15] in image_82809af6.png right screen)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BigDurationNumberBox(
                    label = "Focus Sprint",
                    minutes = selectedFocus,
                    isHighlighted = true,
                    modifier = Modifier.weight(1f)
                )
                BigDurationNumberBox(
                    label = "Short Break",
                    minutes = selectedShortBreak,
                    isHighlighted = false,
                    modifier = Modifier.weight(1f)
                )
                BigDurationNumberBox(
                    label = "Long Break",
                    minutes = selectedLongBreak,
                    isHighlighted = false,
                    modifier = Modifier.weight(1f)
                )
            }

            // Session Length Card with Warm Orange-to-Amber Bar & Dark Diagonal Stripes (image_82809af6.png right)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = extendedColors.pillBackground.copy(alpha = 0.6f),
                border = BorderStroke(0.8.dp, extendedColors.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(extendedColors.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = extendedColors.textPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Session length",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = extendedColors.textPrimary
                            )
                            Text(
                                text = "Focus intervals in one session: $targetSessions (${selectedFocus * targetSessions}m total)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMutedSlate,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Orange-to-Amber Progress Bar with Dark Diagonal Striped Tail (image_82809af6.png)
                    val focusRatio = (selectedFocus.toFloat() / (selectedFocus + selectedShortBreak + selectedLongBreak).toFloat())
                        .coerceIn(0.45f, 0.82f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF14171E))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val step = 10.dp.toPx()
                            var x = 0f
                            while (x < size.width + size.height) {
                                drawLine(
                                    color = VividEmerald.copy(alpha = 0.55f),
                                    start = Offset(x, 0f),
                                    end = Offset(x - size.height, size.height),
                                    strokeWidth = 3.dp.toPx()
                                )
                                x += step
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(focusRatio)
                                .height(22.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(WarmSunsetOrange, AmberGold)
                                    )
                                )
                        )
                    }
                }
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
                                color = if (isSelected) Color(0xFF14171E) else extendedColors.textPrimary,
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
                            color = if (isSelected) WarmSunsetOrange else extendedColors.pillBackground,
                            border = BorderStroke(
                                0.8.dp,
                                if (isSelected) WarmSunsetOrange else extendedColors.divider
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
                                    color = if (isSelected) Color(0xFF14171E) else extendedColors.textPrimary,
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
                            color = if (isSelected) Color(0xFFE6E8EF) else extendedColors.pillBackground,
                            border = BorderStroke(
                                0.8.dp,
                                if (isSelected) Color(0xFFE6E8EF) else extendedColors.divider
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
                                    color = if (isSelected) Color(0xFF14171E) else extendedColors.textPrimary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // 4. Do Not Disturb & Always On Display Toggles Card (Exact match to right panel of image.png)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = extendedColors.pillBackground.copy(alpha = 0.65f),
                border = BorderStroke(0.8.dp, extendedColors.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(extendedColors.surface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DoNotDisturbOn,
                                    contentDescription = null,
                                    tint = extendedColors.textPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "Do Not Disturb",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = extendedColors.textPrimary
                            )
                        }
                        Switch(
                            checked = strictMode,
                            onCheckedChange = { onToggleStrictMode() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = WarmSunsetOrange,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = extendedColors.divider
                            )
                        )
                    }

                    HorizontalDivider(thickness = 0.6.dp, color = extendedColors.divider)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(extendedColors.surface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WbSunny,
                                    contentDescription = null,
                                    tint = extendedColors.textPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "Always On Display",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = extendedColors.textPrimary
                            )
                        }
                        Switch(
                            checked = alwaysOnDisplay,
                            onCheckedChange = { alwaysOnDisplay = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = WarmSunsetOrange,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = extendedColors.divider
                            )
                        )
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
                    contentColor = Color(0xFF14171E)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_timer_settings_button")
            ) {
                Text(
                    text = "Save Timer Intervals",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF14171E)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun BigDurationNumberBox(
    label: String,
    minutes: Int,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            ),
            color = TextMutedSlate
        )
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (isHighlighted) SoftButterPill else extendedColors.pillBackground,
            border = BorderStroke(
                width = if (isHighlighted) 1.2.dp else 0.8.dp,
                color = if (isHighlighted) WarmSunsetOrange else extendedColors.divider
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier.padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$minutes",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 34.sp,
                        letterSpacing = (-1).sp
                    ),
                    color = if (isHighlighted) SoftButterText else extendedColors.textPrimary
                )
            }
        }
    }
}
