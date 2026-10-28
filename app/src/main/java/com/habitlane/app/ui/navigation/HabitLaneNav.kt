package com.habitlane.app.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.habitlane.app.ui.components.CreateHabitSheet
import com.habitlane.app.ui.components.CreateRoutineSheet
import com.habitlane.app.ui.components.CreateTimeBlockSheet
import com.habitlane.app.ui.components.GoogleQuickAddSheet
import com.habitlane.app.ui.components.QuickAddMenuSheet
import com.habitlane.app.ui.components.VoiceTaskSheet
import com.habitlane.app.ui.components.XpElixirCelebrationModal
import com.habitlane.app.ui.components.springPressScale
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
import com.habitlane.app.ui.theme.PinchCoralAccent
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
                        Color(0xFFECEEF2),
                        Color(0xFFF3F4F7),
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
                fadeIn(animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing)) +
                    scaleIn(
                        initialScale = 0.975f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)) +
                    scaleOut(
                        targetScale = 0.985f,
                        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
                    )
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing)) +
                    scaleIn(
                        initialScale = 0.975f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)) +
                    scaleOut(
                        targetScale = 0.985f,
                        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
                    )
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

        // ── Bottom-Anchored Curved Cradle Bar with Raised Center '+' Button ──
        // Inspired by `image_991a9629.png` structure (anchored under the screen with a smooth
        // concave center cradle and elevated circular '+' FAB), dressed in HabitLane's Warm Sunset Orange theme.
        if (isTopLevel) {
            AnchoredCurvedBottomBar(
                leftDestinations = leftDestinations,
                rightDestinations = rightDestinations,
                selectedDestination = selectedDestination,
                isQuickAddOpen = showQuickAddMenu,
                onSelectDestination = { destination ->
                    if (selectedDestination != destination) {
                        navController.navigate(destination) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onQuickAddClick = { showQuickAddMenu = true },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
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
            CreateHabitSheet(
                onDismiss = { showCreateHabitDialog = false },
                onConfirm = { title, frequency, colorHex, _ ->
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

/**
 * Bottom-anchored navigation bar with a sculpted concave center cradle and an elevated
 * circular Sunset-Orange '+' Quick Add button, inspired by `image_991a9629.png`.
 * Includes generous bottom safe padding so the tabs are comfortable to tap when the
 * Android system navigation bar is hidden.
 */
@Composable
private fun AnchoredCurvedBottomBar(
    leftDestinations: List<TopLevelDestination>,
    rightDestinations: List<TopLevelDestination>,
    selectedDestination: TopLevelDestination?,
    isQuickAddOpen: Boolean = false,
    onSelectDestination: (TopLevelDestination) -> Unit,
    onQuickAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fabInteractionSource = remember { MutableInteractionSource() }
    val fabRotation by animateFloatAsState(
        targetValue = if (isQuickAddOpen) 45f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "fabRotation"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.BottomCenter
    ) {
        // 1. Sculpted White Bottom Bar with Cached Center Cradle Curve
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(94.dp)
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val topBarOffset = 14.dp.toPx()
                    val cornerRadius = 26.dp.toPx()
                    val centerX = w / 2f
                    val cradleHalfWidth = 46.dp.toPx()
                    val cradleDepth = 28.dp.toPx()

                    val barPath = Path().apply {
                        moveTo(0f, h)
                        lineTo(0f, topBarOffset + cornerRadius)
                        quadraticTo(0f, topBarOffset, cornerRadius, topBarOffset)

                        // Left flat shoulder leading into the smooth center cradle
                        val cradleStart = centerX - cradleHalfWidth
                        val cradleEnd = centerX + cradleHalfWidth
                        lineTo(cradleStart, topBarOffset)

                        // Smooth cubic curve dipping down to cradle the raised '+' button
                        cubicTo(
                            x1 = cradleStart + cradleHalfWidth * 0.36f,
                            y1 = topBarOffset,
                            x2 = centerX - cradleHalfWidth * 0.42f,
                            y2 = topBarOffset + cradleDepth,
                            x3 = centerX,
                            y3 = topBarOffset + cradleDepth
                        )
                        cubicTo(
                            x1 = centerX + cradleHalfWidth * 0.42f,
                            y1 = topBarOffset + cradleDepth,
                            x2 = cradleEnd - cradleHalfWidth * 0.36f,
                            y2 = topBarOffset,
                            x3 = cradleEnd,
                            y3 = topBarOffset
                        )

                        // Right flat shoulder to top-right corner
                        lineTo(w - cornerRadius, topBarOffset)
                        quadraticTo(w, topBarOffset, w, topBarOffset + cornerRadius)
                        lineTo(w, h)
                        close()
                    }

                    val shadowHeight = topBarOffset + 6.dp.toPx()
                    val shadowBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x14121418)
                        ),
                        startY = 0f,
                        endY = shadowHeight
                    )
                    val borderStroke = Stroke(width = 1.dp.toPx())

                    onDrawBehind {
                        drawRect(
                            brush = shadowBrush,
                            topLeft = Offset.Zero,
                            size = Size(w, shadowHeight)
                        )
                        drawPath(
                            path = barPath,
                            color = Color.White,
                            style = Fill
                        )
                        drawPath(
                            path = barPath,
                            color = Color(0xFFEAECEF),
                            style = borderStroke
                        )
                    }
                }
        ) {
            // Tab Row + Bottom Home Indicator Pill
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 18.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left 3 Tabs (Home, Tasks, Routines)
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        leftDestinations.forEach { destination ->
                            AnchoredBottomBarTab(
                                destination = destination,
                                isSelected = selectedDestination == destination,
                                onClick = { onSelectDestination(destination) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Center Spacer for the Cradle & Raised '+' Button
                    Spacer(modifier = Modifier.width(78.dp))

                    // Right 3 Tabs (Calendar, Focus, Insights)
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rightDestinations.forEach { destination ->
                            AnchoredBottomBarTab(
                                destination = destination,
                                isSelected = selectedDestination == destination,
                                onClick = { onSelectDestination(destination) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Subtle Home Indicator Bar so tabs sit comfortably above the bottom edge
                Box(
                    modifier = Modifier
                        .width(116.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE2E5EC))
                )
            }
        }

        // 2. Elevated Circular '+' Button Nestled in the Center Cradle with Spring Press & Rotation
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-8).dp)
                .size(58.dp)
                .springPressScale(interactionSource = fabInteractionSource, pressedScale = 0.88f)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = DeepInk.copy(alpha = 0.35f),
                    spotColor = DeepInk.copy(alpha = 0.45f)
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF2B2F38),
                            DeepInk,
                            Color(0xFF17191F)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(120f, 160f)
                    )
                )
                .border(BorderStroke(2.5.dp, Color.White), CircleShape)
                .clickable(
                    interactionSource = fabInteractionSource,
                    indication = ripple(bounded = true, color = Color.White)
                ) {
                    onQuickAddClick()
                }
                .testTag("dock_quick_add_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Quick Create",
                tint = Color.White,
                modifier = Modifier
                    .size(27.dp)
                    .graphicsLayer {
                        rotationZ = fabRotation
                    }
            )
        }
    }
}

@Composable
private fun AnchoredBottomBarTab(
    destination: TopLevelDestination,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) DeepInk else Color(0xFF8C93A2),
        animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing),
        label = "tabIconTint"
    )

    val tabBgColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFFF2F3F7) else Color.Transparent,
        animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing),
        label = "tabBgColor"
    )

    val selectedIconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.10f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "selectedIconScale"
    )

    val dotScale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tabDotScale"
    )

    Column(
        modifier = modifier
            .padding(horizontal = 4.dp)
            .springPressScale(interactionSource = interactionSource, pressedScale = 0.88f)
            .clip(RoundedCornerShape(18.dp))
            .background(tabBgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = DeepInk),
                onClick = onClick
            )
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(26.dp)
                .graphicsLayer {
                    scaleX = selectedIconScale
                    scaleY = selectedIconScale
                }
        ) {
            ModernNavDestinationIcon(
                destination = destination,
                isSelected = isSelected,
                tint = iconTint,
                modifier = Modifier.size(23.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(4.5.dp)
                .graphicsLayer {
                    scaleX = dotScale
                    scaleY = dotScale
                }
                .clip(CircleShape)
                .background(if (isSelected || dotScale > 0.05f) PinchCoralAccent else Color.Transparent)
        )
    }
}

/**
 * Custom-drawn modern rounded Iconly & HOMEBAR style vector icons with cached Path geometry.
 */
@Composable
private fun ModernNavDestinationIcon(
    destination: TopLevelDestination,
    isSelected: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    when (destination) {
        TopLevelDestination.Home -> {
            Box(
                modifier = modifier.drawWithCache {
                    val w = size.width
                    val h = size.height
                    val strokeW = 1.95.dp.toPx()

                    val housePath = Path().apply {
                        moveTo(w * 0.26f, h * 0.88f)
                        quadraticTo(w * 0.14f, h * 0.88f, w * 0.14f, h * 0.74f)
                        lineTo(w * 0.14f, h * 0.46f)
                        quadraticTo(w * 0.14f, h * 0.38f, w * 0.21f, h * 0.32f)
                        lineTo(w * 0.42f, h * 0.15f)
                        quadraticTo(w * 0.50f, h * 0.08f, w * 0.58f, h * 0.15f)
                        lineTo(w * 0.79f, h * 0.32f)
                        quadraticTo(w * 0.86f, h * 0.38f, w * 0.86f, h * 0.46f)
                        lineTo(w * 0.86f, h * 0.74f)
                        quadraticTo(w * 0.86f, h * 0.88f, w * 0.74f, h * 0.88f)
                        close()
                    }

                    val filledDoorPath = Path().apply {
                        moveTo(w * 0.39f, h * 0.89f)
                        lineTo(w * 0.39f, h * 0.62f)
                        quadraticTo(w * 0.39f, h * 0.51f, w * 0.50f, h * 0.51f)
                        quadraticTo(w * 0.61f, h * 0.51f, w * 0.61f, h * 0.62f)
                        lineTo(w * 0.61f, h * 0.89f)
                        close()
                    }

                    val outlineDoorPath = Path().apply {
                        moveTo(w * 0.40f, h * 0.87f)
                        lineTo(w * 0.40f, h * 0.64f)
                        quadraticTo(w * 0.40f, h * 0.54f, w * 0.50f, h * 0.54f)
                        quadraticTo(w * 0.60f, h * 0.54f, w * 0.60f, h * 0.64f)
                        lineTo(w * 0.60f, h * 0.87f)
                    }

                    val houseStroke = Stroke(
                        width = strokeW,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val doorStroke = Stroke(
                        width = strokeW * 0.92f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )

                    onDrawBehind {
                        if (isSelected) {
                            drawPath(
                                path = housePath,
                                color = tint,
                                style = Fill
                            )
                            drawPath(
                                path = filledDoorPath,
                                color = Color.White,
                                style = Fill
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.92f),
                                start = Offset(w * 0.41f, h * 0.34f),
                                end = Offset(w * 0.59f, h * 0.34f),
                                strokeWidth = 1.6.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        } else {
                            drawPath(
                                path = housePath,
                                color = tint,
                                style = houseStroke
                            )
                            drawPath(
                                path = outlineDoorPath,
                                color = tint,
                                style = doorStroke
                            )
                        }
                    }
                }
            )
        }

        else -> {
            Icon(
                imageVector = destination.icon,
                contentDescription = destination.title,
                tint = tint,
                modifier = modifier
            )
        }
    }
}
