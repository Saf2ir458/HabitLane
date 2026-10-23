package com.habitlane.app.ui.screens.insights

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.RoyalBlueAccent
import com.habitlane.app.ui.theme.SoftButterPill
import com.habitlane.app.ui.theme.SoftButterText
import com.habitlane.app.ui.theme.SoftLavenderPill
import com.habitlane.app.ui.theme.SoftMintPill
import com.habitlane.app.ui.theme.SoftMintText
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald
import com.habitlane.app.ui.theme.WarmOrangeLight
import com.habitlane.app.ui.theme.WarmOrangeMid
import com.habitlane.app.ui.theme.WarmSunsetOrange

@Composable
fun InsightsScreen(
    modifier: Modifier = Modifier,
    viewModel: InsightsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val extendedColors = HabitLaneTheme.extendedColors
    val momentum = uiState.momentum

    val focusHours = uiState.totalFocusMinutes / 60
    val focusRemMins = uiState.totalFocusMinutes % 60

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = extendedColors.canvas
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 18.dp, bottom = 130.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Header (Reference Image 1 bottom-right "Status" screen) ──────
            item(key = "insights_header") {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Status & Insights",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 28.sp,
                            letterSpacing = (-0.8).sp
                        ),
                        color = extendedColors.textPrimary
                    )
                    Text(
                        text = "Visualize your focus, streaks & long-term growth",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedSlate
                    )
                }
            }

            // ── 1. Two Clean White Stat Cards ("Focus" & "Tasks Done" — Reference Image 1) ──
            item(key = "clean_white_stat_pair") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(22.dp),
                        color = extendedColors.surface,
                        border = BorderStroke(0.8.dp, extendedColors.divider)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Focus Time",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TextMutedSlate
                            )
                            Text(
                                text = "${focusHours}h ${focusRemMins}m",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 26.sp
                                ),
                                color = extendedColors.textPrimary
                            )
                            Surface(
                                shape = CircleShape,
                                color = SoftButterPill
                            ) {
                                Text(
                                    text = "⚡ ${uiState.totalHabitCheckins} habit logs",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftButterText,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(22.dp),
                        color = extendedColors.surface,
                        border = BorderStroke(0.8.dp, extendedColors.divider)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Tasks Done",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TextMutedSlate
                            )
                            Text(
                                text = "${uiState.totalCompletedTasks}",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 26.sp
                                ),
                                color = extendedColors.textPrimary
                            )
                            Surface(
                                shape = CircleShape,
                                color = SoftMintPill
                            ) {
                                Text(
                                    text = "★ +${momentum.totalXp} Total XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftMintText,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ── 2. "Your Focus Journey" Warm Sunset Orange Bar Chart Card (Reference Image 1) ──
            item(key = "warm_orange_journey_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(26.dp),
                    color = extendedColors.surface,
                    border = BorderStroke(0.8.dp, extendedColors.divider)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Your Focus Journey",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp
                                    ),
                                    color = extendedColors.textPrimary
                                )
                                Text(
                                    text = "${uiState.rangeConsistencyPercent}% active consistency (${uiState.activeDaysInRange}/${uiState.selectedRange.days}d)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMutedSlate
                                )
                            }

                            // Warm Orange Capsule Range Toggle ("Last 7 days" / "30 days" — Reference Image 1)
                            Surface(
                                shape = CircleShape,
                                color = WarmSunsetOrange,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        val next = if (uiState.selectedRange == AnalyticsRange.WEEKLY) {
                                            AnalyticsRange.MONTHLY
                                        } else {
                                            AnalyticsRange.WEEKLY
                                        }
                                        viewModel.selectRange(next)
                                    }
                            ) {
                                Text(
                                    text = if (uiState.selectedRange == AnalyticsRange.WEEKLY) "Last 7 days ▾" else "Last 30 days ▾",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }

                        val maxBarXp = (uiState.barPoints.maxOfOrNull { it.xpEarned } ?: 60).coerceAtLeast(60)
                        val visibleBars = if (uiState.selectedRange == AnalyticsRange.WEEKLY) {
                            uiState.barPoints
                        } else {
                            uiState.barPoints.takeLast(10)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            visibleBars.forEach { bar ->
                                val fraction = (bar.xpEarned.toFloat() / maxBarXp.toFloat()).coerceIn(0.15f, 1f)
                                val barBrush = when {
                                    bar.isShieldProtected -> Brush.verticalGradient(
                                        listOf(RoyalBlueAccent, RoyalBlueAccent.copy(alpha = 0.7f))
                                    )
                                    bar.xpEarned > 0 -> Brush.verticalGradient(
                                        listOf(WarmSunsetOrange, WarmOrangeMid)
                                    )
                                    else -> Brush.verticalGradient(
                                        listOf(WarmOrangeLight, WarmOrangeLight)
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    if (bar.xpEarned > 0 && visibleBars.size <= 7) {
                                        Text(
                                            text = "${bar.xpEarned}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = SoftButterText,
                                            fontSize = 9.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(if (visibleBars.size <= 7) 26.dp else 14.dp)
                                            .height(92.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(extendedColors.pillBackground),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .fillMaxHeight(fraction)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(barBrush)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = bar.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextMutedSlate,
                                        fontSize = 10.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── 3. Concentric Multi-Ring Overview Card (Reference Image 3 Center Card) ──
            item(key = "concentric_rings_card") {
                val taskPct = (uiState.totalCompletedTasks * 12).coerceIn(25, 100)
                val habitPct = (uiState.totalHabitCheckins * 15).coerceIn(30, 100)
                val focusPct = uiState.rangeConsistencyPercent.coerceIn(35, 100)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(26.dp),
                    color = extendedColors.surface,
                    border = BorderStroke(0.8.dp, extendedColors.divider)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Left: 3 Concentric Progress Rings (Blue, Orange, Emerald — Reference Image 3)
                        Box(
                            modifier = Modifier.size(116.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val rings = listOf(
                                    Triple(RoyalBlueAccent, focusPct / 100f, 0f),
                                    Triple(WarmSunsetOrange, taskPct / 100f, 14.dp.toPx()),
                                    Triple(VividEmerald, habitPct / 100f, 28.dp.toPx())
                                )
                                val strokeW = 8.5.dp.toPx()

                                rings.forEach { (color, progress, inset) ->
                                    val diameter = size.minDimension - strokeW - inset * 2f
                                    val topLeft = Offset(strokeW / 2f + inset, strokeW / 2f + inset)
                                    val arcSize = Size(diameter, diameter)

                                    drawArc(
                                        color = color.copy(alpha = 0.14f),
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                    )

                                    drawArc(
                                        color = color,
                                        startAngle = -90f,
                                        sweepAngle = (progress * 360f).coerceAtLeast(24f),
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(20.dp))

                        // Right: Clean Legend with Percentages (Reference Image 3)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ConcentricLegendRow(
                                dotColor = RoyalBlueAccent,
                                label = "Consistency",
                                percentText = "$focusPct%"
                            )
                            ConcentricLegendRow(
                                dotColor = WarmSunsetOrange,
                                label = "All Tasks",
                                percentText = "$taskPct%"
                            )
                            ConcentricLegendRow(
                                dotColor = VividEmerald,
                                label = "Daily Habits",
                                percentText = "$habitPct%"
                            )
                        }
                    }
                }
            }

            // ── 4. Player Rank & 3-Day Grace Shield Vault Card ──────────────
            item(key = "rank_and_shields_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(26.dp),
                    color = extendedColors.surface,
                    border = BorderStroke(0.8.dp, extendedColors.divider)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(SoftButterPill),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = WarmSunsetOrange,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Level ${momentum.levelInfo.level} • ${momentum.levelInfo.rankTitle}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = extendedColors.textPrimary
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = SoftButterPill
                                        ) {
                                            Text(
                                                text = "${momentum.levelInfo.multiplier}x XP",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = SoftButterText,
                                                fontSize = 10.sp,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${momentum.totalXp} Total XP • ${momentum.levelInfo.xpIntoCurrentLevel}/${momentum.levelInfo.xpNeededForNextLevel} XP to next rank",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMutedSlate,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        val animatedLevelProgress by animateFloatAsState(
                            targetValue = momentum.levelInfo.levelProgress.coerceIn(0.05f, 1f),
                            animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
                            label = "levelProgress"
                        )

                        LinearProgressIndicator(
                            progress = { animatedLevelProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape),
                            color = WarmSunsetOrange,
                            trackColor = extendedColors.pillBackground,
                            strokeCap = StrokeCap.Round
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                color = extendedColors.pillBackground
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = WarmSunsetOrange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "${momentum.streakDays} Day Streak",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = extendedColors.textPrimary
                                        )
                                        Text(
                                            text = "Best: ${momentum.bestStreakDays}d",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMutedSlate,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }

                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                color = extendedColors.pillBackground
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = RoyalBlueAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "${momentum.streakShields}/${momentum.maxShields} Shields",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = extendedColors.textPrimary
                                        )
                                        Text(
                                            text = "Covers 1–3 missed days",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalBlueAccent,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── 5. Daily Quests Strip ────────────────────────────────────────
            item(key = "daily_quests_section") {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Today's Momentum Quests",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = extendedColors.textPrimary
                    )

                    uiState.dailyQuests.forEach { quest ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = extendedColors.surface,
                            border = BorderStroke(
                                width = 0.8.dp,
                                color = if (quest.isCompleted) VividEmerald.copy(alpha = 0.45f) else extendedColors.divider
                            )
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
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(if (quest.isCompleted) SoftMintPill else SoftButterPill),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (quest.isCompleted) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = if (quest.isCompleted) SoftMintText else WarmSunsetOrange,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = quest.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = extendedColors.textPrimary,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = quest.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMutedSlate,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = if (quest.isCompleted) SoftMintPill else SoftButterPill
                                ) {
                                    Text(
                                        text = if (quest.isCompleted) "✓ ${quest.xpRewardText}" else "${quest.progress}/${quest.target} • ${quest.xpRewardText}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (quest.isCompleted) SoftMintText else SoftButterText,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── 6. 12-Week Momentum Matrix ───────────────────────────────────
            item(key = "heatmap_section") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = extendedColors.surface,
                    border = BorderStroke(0.8.dp, extendedColors.divider)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "12-Week Momentum Matrix",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = extendedColors.textPrimary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(WarmSunsetOrange)
                                )
                                Text(
                                    text = "Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMutedSlate,
                                    fontSize = 10.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(RoyalBlueAccent)
                                )
                                Text(
                                    text = "Shielded",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMutedSlate,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        val weeks = uiState.heatmapCells.chunked(7)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            weeks.forEach { weekCells ->
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    weekCells.forEach { cell ->
                                        val cellColor = when {
                                            cell.isShieldProtected -> RoyalBlueAccent
                                            cell.intensityLevel == 4 -> WarmSunsetOrange
                                            cell.intensityLevel == 3 -> WarmOrangeMid
                                            cell.intensityLevel == 2 -> WarmSunsetOrange.copy(alpha = 0.45f)
                                            cell.intensityLevel == 1 -> WarmOrangeLight
                                            else -> extendedColors.pillBackground
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(cellColor)
                                                .then(
                                                    if (cell.isToday) {
                                                        Modifier.border(
                                                            1.2.dp,
                                                            DeepInk,
                                                            RoundedCornerShape(4.dp)
                                                        )
                                                    } else Modifier
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── 7. Milestone Badges Vault ────────────────────────────────────
            item(key = "milestone_badges_vault") {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val unlockedCount = uiState.badges.count { it.isUnlocked }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Milestone Badges Vault",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            ),
                            color = extendedColors.textPrimary
                        )
                        Text(
                            text = "$unlockedCount/${uiState.badges.size} Unlocked",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = WarmSunsetOrange,
                            fontSize = 12.sp
                        )
                    }

                    uiState.badges.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { badge ->
                                MilestoneBadgeCard(
                                    badge = badge,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConcentricLegendRow(
    dotColor: Color,
    label: String,
    percentText: String
) {
    val extendedColors = HabitLaneTheme.extendedColors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = extendedColors.textPrimary
            )
        }
        Text(
            text = percentText,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = TextMutedSlate
        )
    }
}

@Composable
private fun MilestoneBadgeCard(
    badge: MilestoneBadge,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val badgeIcon = when (badge.iconKey) {
        "bolt" -> Icons.Default.Bolt
        "star" -> Icons.Default.Star
        "play" -> Icons.Default.PlayArrow
        "timer" -> Icons.Default.Timer
        "shield" -> Icons.Default.Shield
        "fire" -> Icons.Default.LocalFireDepartment
        "trophy" -> Icons.Default.EmojiEvents
        else -> Icons.Default.WorkspacePremium
    }

    val accentColor = if (badge.isUnlocked) VividEmerald else WarmSunsetOrange

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = extendedColors.surface,
        border = BorderStroke(
            width = 0.8.dp,
            color = if (badge.isUnlocked) VividEmerald.copy(alpha = 0.45f) else extendedColors.divider
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            if (badge.isUnlocked) SoftMintPill else SoftButterPill
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = badgeIcon,
                        contentDescription = null,
                        tint = if (badge.isUnlocked) SoftMintText else WarmSunsetOrange,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = if (badge.isUnlocked) "UNLOCKED" else "${badge.currentValue}/${badge.targetValue}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (badge.isUnlocked) SoftMintText else TextMutedSlate,
                    fontSize = 9.sp
                )
            }

            Text(
                text = badge.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = extendedColors.textPrimary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = badge.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextMutedSlate,
                fontSize = 11.sp,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(extendedColors.pillBackground)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(if (badge.isUnlocked) 1f else badge.progressFraction.coerceAtLeast(0.06f))
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }
        }
    }
}
