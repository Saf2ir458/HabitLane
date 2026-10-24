package com.habitlane.app.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.habitlane.app.data.local.UserPreferencesManager
import com.habitlane.app.ui.components.CreateRoutineSheet
import com.habitlane.app.ui.components.CreateTimeBlockSheet
import com.habitlane.app.ui.components.GoogleQuickAddSheet
import com.habitlane.app.ui.components.QuickAddMenuSheet
import com.habitlane.app.ui.components.VoiceTaskSheet
import com.habitlane.app.ui.components.XpElixirCelebrationModal
import com.habitlane.app.ui.screens.calendar.CalendarScreen
import com.habitlane.app.ui.screens.care.AddMedicationSheet
import com.habitlane.app.ui.screens.focus.FocusScreen
import com.habitlane.app.ui.screens.focus.FocusViewModel
import com.habitlane.app.ui.screens.home.HomeScreen
import com.habitlane.app.ui.screens.home.HomeViewModel
import com.habitlane.app.ui.screens.insights.InsightsScreen
import com.habitlane.app.ui.screens.routines.RoutineDetailScreen
import com.habitlane.app.ui.screens.routines.RoutinesScreen
import com.habitlane.app.ui.screens.tasks.TasksScreen
import com.habitlane.app.ui.theme.AmberGold
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.WarmSunsetOrange
import com.habitlane.app.ui.util.SoundManager

val TOP_LEVEL_DESTINATIONS = listOf(
    TopLevelDestination.Home,
    TopLevelDestination.Tasks,
    TopLevelDestination.Routines,
    TopLevelDestination.Calendar,
    TopLevelDestination.Focus,
    TopLevelDestination.Insights
)

@Composable
fun HabitLaneApp() {
    val context = LocalContext.current
    val userPrefs = remember { UserPreferencesManager.getInstance(context) }
    val soundManager = remember { SoundManager.getInstance(context) }
    val latestXpGainEvent by userPrefs.latestXpGainEvent.collectAsState()
    val soundEnabled by userPrefs.soundAndHapticsEnabled.collectAsState()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val extendedColors = HabitLaneTheme.extendedColors

    val homeViewModel: HomeViewModel = viewModel()
    val focusViewModel: FocusViewModel = viewModel()

    var showQuickAddMenu by remember { mutableStateOf(false) }
    var showVoiceTaskSheet by remember { mutableStateOf(false) }
    var showAddTaskSheet by remember { mutableStateOf(false) }
    var showCreateTimeBlockSheet by remember { mutableStateOf(false) }
    var showCreateRoutineSheet by remember { mutableStateOf(false) }
    var showCreateHabitDialog by remember { mutableStateOf(false) }
    var showAddMedicationSheet by remember { mutableStateOf(false) }

    LaunchedEffect(latestXpGainEvent) {
        if (latestXpGainEvent != null && soundEnabled) {
            soundManager.playCompleteChime()
        }
    }

    val selectedDestination = remember(currentDestination) {
        TOP_LEVEL_DESTINATIONS.firstOrNull { destination ->
            currentDestination?.hierarchy?.any {
                it.route?.contains(destination::class.simpleName ?: "") == true
            } == true
        }
    }
    val isTopLevel = selectedDestination != null

    val leftDestinations = remember { TOP_LEVEL_DESTINATIONS.take(3) }
    val rightDestinations = remember { TOP_LEVEL_DESTINATIONS.drop(3) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val baseColor = Color(0xFFF5F6F8)
                val softTopAura = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF4EC),
                        Color(0xFFF9F8F7),
                        baseColor
                    )
                )
                onDrawBehind {
                    drawRect(brush = softTopAura)
                }
            }
    ) {
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.Home,
            modifier = Modifier.fillMaxSize(),
            enterTransition = {
                fadeIn(animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing))
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing))
            }
        ) {
            composable<TopLevelDestination.Home> {
                HomeScreen(
                    viewModel = homeViewModel,
                    onRoutineClick = { routineData ->
                        navController.navigate(
                            RoutineDetailDestination(
                                routineId = routineData.routineIdLong,
                                routineTitle = routineData.title,
                                accentColorHex = routineData.accentColorHex
                            )
                        )
                    },
                    onNavigateToInsights = {
                        navController.navigate(TopLevelDestination.Insights) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenQuickAdd = { showQuickAddMenu = true },
                    onFocusTask = { task ->
                        focusViewModel.selectTask(task, autoStart = true)
                        navController.navigate(TopLevelDestination.Focus) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenVoiceAssistant = { showVoiceTaskSheet = true }
                )
            }

            composable<TopLevelDestination.Tasks> {
                TasksScreen(
                    onFocusTask = { task ->
                        focusViewModel.selectTask(task, autoStart = true)
                        navController.navigate(TopLevelDestination.Focus) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenVoiceAssistant = { showVoiceTaskSheet = true }
                )
            }

            composable<TopLevelDestination.Routines> {
                RoutinesScreen(
                    onRoutineClick = { routineData ->
                        navController.navigate(
                            RoutineDetailDestination(
                                routineId = routineData.routineIdLong,
                                routineTitle = routineData.title,
                                accentColorHex = routineData.accentColorHex
                            )
                        )
                    }
                )
            }

            composable<TopLevelDestination.Calendar> {
                CalendarScreen()
            }

            composable<TopLevelDestination.Focus> {
                FocusScreen(viewModel = focusViewModel)
            }

            composable<TopLevelDestination.Insights> {
                InsightsScreen()
            }

            composable<RoutineDetailDestination>(
                enterTransition = {
                    fadeIn(tween(200)) + slideInHorizontally(
                        initialOffsetX = { it / 6 },
                        animationSpec = tween(200, easing = FastOutSlowInEasing)
                    )
                },
                popExitTransition = {
                    fadeOut(tween(160)) + slideOutHorizontally(
                        targetOffsetX = { it / 6 },
                        animationSpec = tween(160, easing = FastOutSlowInEasing)
                    )
                }
            ) { backStackEntry ->
                val detailRoute = backStackEntry.toRoute<RoutineDetailDestination>()
                RoutineDetailScreen(
                    routineId = detailRoute.routineId,
                    routineTitle = detailRoute.routineTitle,
                    accentColorHex = detailRoute.accentColorHex,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        // ── Floating Black Capsule Dock with Integrated Center '+' Button (Reference image.png) ──
        if (isTopLevel) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(start = 18.dp, end = 18.dp, bottom = 14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(36.dp),
                    color = DeepInk,
                    shadowElevation = 0.dp,
                    border = BorderStroke(1.dp, Color(0xFF2D2832)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(36.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        leftDestinations.forEach { destination ->
                            DockCircularTabButton(
                                destination = destination,
                                isSelected = selectedDestination == destination,
                                onClick = {
                                    if (selectedDestination != destination) {
                                        navController.navigate(destination) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            )
                        }

                        // Integrated Center '+' Button with Luminous Sunset-Orange Ring (Exact match to image.png)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .drawWithCache {
                                    val ringBrush = Brush.linearGradient(
                                        colors = listOf(
                                            WarmSunsetOrange,
                                            AmberGold,
                                            WarmSunsetOrange
                                        ),
                                        start = Offset(0f, 0f),
                                        end = Offset(size.width, size.height)
                                    )
                                    val innerGlow = Brush.radialGradient(
                                        colors = listOf(
                                            WarmSunsetOrange.copy(alpha = 0.42f),
                                            Color.Transparent
                                        ),
                                        center = Offset(size.width * 0.5f, size.height * 0.8f),
                                        radius = size.width * 0.65f
                                    )
                                    onDrawBehind {
                                        drawCircle(color = Color(0xFF201E22))
                                        drawCircle(brush = innerGlow)
                                        drawCircle(
                                            brush = ringBrush,
                                            radius = (size.minDimension / 2f) - 1.2.dp.toPx(),
                                            style = Stroke(width = 1.8.dp.toPx())
                                        )
                                    }
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = true, color = WarmSunsetOrange)
                                ) {
                                    showQuickAddMenu = true
                                }
                                .testTag("dock_quick_add_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Quick Create",
                                tint = WarmSunsetOrange,
                                modifier = Modifier.size(23.dp)
                            )
                        }

                        rightDestinations.forEach { destination ->
                            DockCircularTabButton(
                                destination = destination,
                                isSelected = selectedDestination == destination,
                                onClick = {
                                    if (selectedDestination != destination) {
                                        navController.navigate(destination) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // ── Universal Dock '+' Creation Sheets ──────────────────────────────
        if (showQuickAddMenu) {
            QuickAddMenuSheet(
                onDismiss = { showQuickAddMenu = false },
                onSelectVoiceTask = { showVoiceTaskSheet = true },
                onSelectTask = { showAddTaskSheet = true },
                onSelectTimeBlock = { showCreateTimeBlockSheet = true },
                onSelectRoutine = { showCreateRoutineSheet = true },
                onSelectHabit = { showCreateHabitDialog = true },
                onSelectMedication = { showAddMedicationSheet = true }
            )
        }

        if (showVoiceTaskSheet) {
            VoiceTaskSheet(
                onDismiss = { showVoiceTaskSheet = false },
                onCreateVoiceTask = { title, targetDate, scheduledHour, scheduledMinute, durationMinutes, priority, category, startTimerImmediately ->
                    homeViewModel.addVoiceParsedTask(
                        title = title,
                        targetDate = targetDate,
                        scheduledHour = scheduledHour,
                        scheduledMinute = scheduledMinute,
                        durationMinutes = durationMinutes,
                        priority = priority,
                        category = category
                    )
                    showVoiceTaskSheet = false
                    if (startTimerImmediately) {
                        focusViewModel.startForCustomTask(
                            title = title,
                            durationMinutes = durationMinutes,
                            priority = priority
                        )
                        navController.navigate(TopLevelDestination.Focus) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }

        if (showAddTaskSheet) {
            GoogleQuickAddSheet(
                onDismiss = { showAddTaskSheet = false },
                onSaveTask = { title, durationMinutes, priority ->
                    homeViewModel.quickAddTask(
                        title = title,
                        durationMinutes = durationMinutes,
                        priority = priority
                    )
                    showAddTaskSheet = false
                }
            )
        }

        if (showCreateTimeBlockSheet) {
            CreateTimeBlockSheet(
                onDismiss = { showCreateTimeBlockSheet = false },
                onSave = { title, startHour, startMinute, durationMinutes, colorHex, category ->
                    homeViewModel.addTimeBlock(
                        title = title,
                        startHour = startHour,
                        startMinute = startMinute,
                        durationMinutes = durationMinutes,
                        colorHex = colorHex,
                        category = category
                    )
                    showCreateTimeBlockSheet = false
                }
            )
        }

        if (showCreateRoutineSheet) {
            CreateRoutineSheet(
                onDismiss = { showCreateRoutineSheet = false },
                onSave = { title, category, iconName, colorHex, steps ->
                    homeViewModel.createNewRoutine(
                        title = title,
                        category = category,
                        iconName = iconName,
                        colorHex = colorHex,
                        steps = steps
                    )
                    showCreateRoutineSheet = false
                }
            )
        }

        if (showCreateHabitDialog) {
            DockQuickHabitDialog(
                onDismiss = { showCreateHabitDialog = false },
                onConfirm = { title, frequency, colorHex ->
                    homeViewModel.addHabit(
                        title = title,
                        frequency = frequency,
                        colorHex = colorHex
                    )
                    showCreateHabitDialog = false
                }
            )
        }

        if (showAddMedicationSheet) {
            AddMedicationSheet(
                onDismiss = { showAddMedicationSheet = false },
                onSaveMedication = { name, dosage, frequencyType, timesPerDay, doseTimes, intervalDays, guidance ->
                    homeViewModel.addMedication(
                        name = name,
                        dosage = dosage,
                        frequencyType = frequencyType,
                        timesPerDay = timesPerDay,
                        doseTimes = doseTimes,
                        intervalDays = intervalDays,
                        guidance = guidance
                    )
                    showAddMedicationSheet = false
                }
            )
        }

        // ── Alchemy Elixir XP Combo Celebration Modal (`image_9507df34.png`) ──
        latestXpGainEvent?.let { xpEvent ->
            XpElixirCelebrationModal(
                event = xpEvent,
                onDismiss = {
                    userPrefs.dismissLatestXpGainEvent()
                }
            )
        }
    }
}

@Composable
private fun DockCircularTabButton(
    destination: TopLevelDestination,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val activeBgColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.Transparent,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "dockTabBg"
    )
    val contentTint by animateColorAsState(
        targetValue = if (isSelected) DeepInk else Color(0xFFA1A7B3),
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "dockTabTint"
    )

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(activeBgColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = WarmSunsetOrange),
                onClick = onClick
            )
            .padding(
                horizontal = if (isSelected) 11.dp else 9.dp,
                vertical = 9.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = destination.icon,
            contentDescription = destination.title,
            tint = contentTint,
            modifier = Modifier.size(18.dp)
        )
        if (isSelected) {
            Text(
                text = destination.title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    letterSpacing = (-0.2).sp
                ),
                color = DeepInk,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DockQuickHabitDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, frequency: String, colorHex: String) -> Unit
) {
    val extendedColors = HabitLaneTheme.extendedColors
    var title by remember { mutableStateOf("") }
    var selectedFrequency by remember { mutableStateOf("DAILY") }
    var selectedColor by remember { mutableStateOf("#FF6B2B") }

    val frequencies = listOf("DAILY", "WEEKLY")
    val colors = listOf("#FF6B2B", "#10B981", "#38BDF8", "#F59E0B", "#F43F5E")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extendedColors.surface,
        title = {
            Text(
                text = "Create Daily Habit",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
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
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = extendedColors.textPrimary,
                        unfocusedTextColor = extendedColors.textPrimary,
                        focusedBorderColor = WarmSunsetOrange,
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
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) WarmSunsetOrange else extendedColors.pillBackground,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedFrequency = freq }
                        ) {
                            Text(
                                text = freq,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color.White else TextMutedSlate,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Text("Accent Color", style = MaterialTheme.typography.labelSmall, color = TextMutedSlate)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colors.forEach { hex ->
                        val color = Color(android.graphics.Color.parseColor(hex))
                        val isSelected = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(30.dp)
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
                        onConfirm(title, selectedFrequency, selectedColor)
                    }
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WarmSunsetOrange,
                    contentColor = Color.White
                )
            ) {
                Text("Create Habit", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMutedSlate)
            }
        }
    )
}
