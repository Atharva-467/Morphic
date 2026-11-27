package com.morphic.habittracker.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.morphic.habittracker.R
import com.morphic.habittracker.ui.screens.detail.HabitDetailRoute
import com.morphic.habittracker.ui.screens.editor.HabitEditorRoute
import com.morphic.habittracker.ui.screens.settings.SettingsRoute as SettingsDestination
import com.morphic.habittracker.ui.screens.stats.StatsRoute as StatsDestination
import com.morphic.habittracker.ui.screens.timer.StudyTimerRoute as StudyTimerDestination
import com.morphic.habittracker.ui.screens.today.TodayRoute
import kotlin.reflect.KClass

private data class BottomNavDestination(
    val route: Any,
    val routeClass: KClass<*>,
    val labelResId: Int,
    val icon: ImageVector,
)

private val TopLevelDestinations = listOf(
    BottomNavDestination(
        route = TodayRoute,
        routeClass = TodayRoute::class,
        labelResId = R.string.nav_today,
        icon = Icons.Rounded.CheckCircle,
    ),
    BottomNavDestination(
        route = StatsRoute,
        routeClass = StatsRoute::class,
        labelResId = R.string.nav_stats,
        icon = Icons.Rounded.BarChart,
    ),
    BottomNavDestination(
        route = SettingsRoute,
        routeClass = SettingsRoute::class,
        labelResId = R.string.nav_settings,
        icon = Icons.Rounded.Settings,
    ),
)

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val showBottomBar = currentDestination?.hierarchy?.any { dest ->
        TopLevelDestinations.any { topLevel -> dest.hasRoute(topLevel.routeClass) }
    } ?: true

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    TopLevelDestinations.forEach { destination ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.hasRoute(destination.routeClass)
                        } == true
                        val label = stringResource(destination.labelResId)
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = label,
                                )
                            },
                            label = { Text(label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TodayRoute,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(260),
                ) + fadeIn(animationSpec = tween(220))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(180))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(220))
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(240),
                ) + fadeOut(animationSpec = tween(180))
            },
        ) {
            composable<TodayRoute>(
                enterTransition = { fadeIn(animationSpec = tween(180)) },
                exitTransition = { fadeOut(animationSpec = tween(180)) },
            ) {
                TodayRoute(
                    onCreateHabit = { navController.navigate(HabitEditorRoute(habitId = null)) },
                    onHabitClick = { habitId -> navController.navigate(HabitDetailRoute(habitId)) },
                    onStartTimer = { habitId -> navController.navigate(StudyTimerRoute(habitId)) },
                    onOpenSettingsBackup = {
                        navController.navigate(SettingsRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
            composable<StatsRoute>(
                enterTransition = { fadeIn(animationSpec = tween(180)) },
                exitTransition = { fadeOut(animationSpec = tween(180)) },
            ) {
                StatsDestination(
                    onCreateHabit = { navController.navigate(HabitEditorRoute(habitId = null)) },
                )
            }
            composable<SettingsRoute>(
                enterTransition = { fadeIn(animationSpec = tween(180)) },
                exitTransition = { fadeOut(animationSpec = tween(180)) },
            ) {
                SettingsDestination()
            }
            composable<HabitDetailRoute> {
                HabitDetailRoute(
                    onBack = { navController.popBackStack() },
                    onEditHabit = { habitId -> navController.navigate(HabitEditorRoute(habitId)) },
                )
            }
            composable<HabitEditorRoute> {
                HabitEditorRoute(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                )
            }
            composable<StudyTimerRoute> {
                StudyTimerDestination(
                    onBack = { navController.popBackStack() },
                )
            }

        }
    }
}
