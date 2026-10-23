package com.habitlane.app.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.habitlane.app.ui.screens.calendar.CalendarScreen
import com.habitlane.app.ui.screens.focus.FocusScreen
import com.habitlane.app.ui.screens.home.HomeScreen
import com.habitlane.app.ui.screens.insights.InsightsScreen
import com.habitlane.app.ui.screens.routines.RoutineDetailScreen
import com.habitlane.app.ui.screens.routines.RoutinesScreen
import com.habitlane.app.ui.screens.tasks.TasksScreen
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.WarmSunsetOrange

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
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val extendedColors = HabitLaneTheme.extendedColors

    val isTopLevel = TOP_LEVEL_DESTINATIONS.any { destination ->
        currentDestination?.hierarchy?.any {
            it.route?.contains(destination::class.simpleName ?: "") == true
        } == true
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = extendedColors.canvas,
        bottomBar = {
            if (isTopLevel) {
                // Reference Image 1 Floating Deep Charcoal Capsule with Warm Sunset Orange Active Circle/Pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = DeepInk,
                        shadowElevation = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TOP_LEVEL_DESTINATIONS.forEach { destination ->
                                val isSelected = currentDestination?.hierarchy?.any {
                                    it.route?.contains(destination::class.simpleName ?: "") == true
                                } == true

                                val activeBgColor by animateColorAsState(
                                    targetValue = if (isSelected) WarmSunsetOrange else Color(0xFF27272A),
                                    animationSpec = tween(durationMillis = 200),
                                    label = "tabBg"
                                )
                                val contentTint by animateColorAsState(
                                    targetValue = if (isSelected) Color.White else Color(0xFFA1A1AA),
                                    animationSpec = tween(durationMillis = 200),
                                    label = "tabTint"
                                )

                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(activeBgColor)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = ripple(bounded = true, color = WarmSunsetOrange)
                                        ) {
                                            navController.navigate(destination) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                        .padding(
                                            horizontal = if (isSelected) 13.dp else 10.dp,
                                            vertical = 9.dp
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = destination.icon,
                                            contentDescription = destination.title,
                                            tint = contentTint,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        AnimatedVisibility(
                                            visible = isSelected,
                                            enter = fadeIn() + expandHorizontally(),
                                            exit = fadeOut() + shrinkHorizontally()
                                        ) {
                                            Text(
                                                text = destination.title,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.Home,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            enterTransition = {
                fadeIn(animationSpec = tween(280)) + slideInHorizontally(
                    initialOffsetX = { fullWidth -> fullWidth / 8 },
                    animationSpec = tween(280)
                )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(220)) + slideOutHorizontally(
                    targetOffsetX = { fullWidth -> -fullWidth / 8 },
                    animationSpec = tween(220)
                )
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(280)) + slideInHorizontally(
                    initialOffsetX = { fullWidth -> -fullWidth / 8 },
                    animationSpec = tween(280)
                )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(220)) + slideOutHorizontally(
                    targetOffsetX = { fullWidth -> fullWidth / 8 },
                    animationSpec = tween(220)
                )
            }
        ) {
            composable<TopLevelDestination.Home> {
                HomeScreen(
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
                    }
                )
            }

            composable<TopLevelDestination.Tasks> {
                TasksScreen()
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
                FocusScreen()
            }

            composable<TopLevelDestination.Insights> {
                InsightsScreen()
            }

            composable<RoutineDetailDestination> { backStackEntry ->
                val detailRoute = backStackEntry.toRoute<RoutineDetailDestination>()
                RoutineDetailScreen(
                    routineId = detailRoute.routineId,
                    routineTitle = detailRoute.routineTitle,
                    accentColorHex = detailRoute.accentColorHex,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
