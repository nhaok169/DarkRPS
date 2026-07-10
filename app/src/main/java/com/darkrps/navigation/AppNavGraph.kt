package com.darkrps.navigation



import androidx.compose.foundation.layout.padding

import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.filled.Analytics

import androidx.compose.material.icons.filled.Person

import androidx.compose.material.icons.filled.Settings

import androidx.compose.material.icons.filled.SportsEsports

import androidx.compose.material.icons.filled.Tune

import androidx.compose.material3.Icon

import androidx.compose.material3.MaterialTheme

import androidx.compose.material3.NavigationBar

import androidx.compose.material3.NavigationBarDefaults

import androidx.compose.material3.NavigationBarItem

import androidx.compose.material3.NavigationBarItemDefaults

import androidx.compose.material3.Scaffold

import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.runtime.getValue

import androidx.compose.ui.Modifier

import androidx.compose.ui.res.stringResource

import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation.NavDestination.Companion.hierarchy

import androidx.navigation.NavGraph.Companion.findStartDestination

import androidx.navigation.compose.NavHost

import androidx.navigation.compose.composable

import androidx.navigation.compose.currentBackStackEntryAsState

import androidx.navigation.compose.rememberNavController

import com.darkrps.AppContainer

import com.darkrps.R

import com.darkrps.feature.analysis.AnalysisScreen

import com.darkrps.feature.analysis.AnalysisViewModel

import com.darkrps.feature.help.HelpScreen

import com.darkrps.feature.match.MatchScreen

import com.darkrps.feature.match.MatchViewModel

import com.darkrps.feature.opponent.OpponentScreen

import com.darkrps.feature.opponent.OpponentViewModel

import com.darkrps.feature.settings.SettingsScreen

import com.darkrps.feature.settings.SettingsViewModel

import com.darkrps.feature.strategy.StrategyScreen

import com.darkrps.feature.strategy.StrategyViewModel

import com.darkrps.ui.theme.AccentRed

import com.darkrps.ui.theme.DarkSurface



object Routes {

    const val MATCH = "match"

    const val OPPONENT = "opponent"

    const val OPPONENT_PICK = "opponent_pick"

    const val STRATEGY = "strategy"

    const val ANALYSIS = "analysis"

    const val SETTINGS = "settings"

    const val HELP = "help"

}



private data class BottomNavItem(

    val route: String,

    val labelRes: Int,

    val icon: androidx.compose.ui.graphics.vector.ImageVector,

)



private fun isTabSelected(currentRoute: String?, tabRoute: String): Boolean {

    if (currentRoute == null) return false

    return when (tabRoute) {

        Routes.OPPONENT -> currentRoute == Routes.OPPONENT || currentRoute == Routes.OPPONENT_PICK

        Routes.ANALYSIS -> currentRoute == Routes.ANALYSIS

        else -> currentRoute == tabRoute

    }

}



@Composable

fun AppNavGraph(container: AppContainer) {

    val navController = rememberNavController()

    val navItems = listOf(

        BottomNavItem(Routes.MATCH, R.string.nav_match, Icons.Default.SportsEsports),

        BottomNavItem(Routes.OPPONENT, R.string.nav_opponent, Icons.Default.Person),

        BottomNavItem(Routes.STRATEGY, R.string.nav_strategy, Icons.Default.Tune),

        BottomNavItem(Routes.ANALYSIS, R.string.nav_analysis, Icons.Default.Analytics),

        BottomNavItem(Routes.SETTINGS, R.string.nav_settings, Icons.Default.Settings),

    )



    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val currentRoute = navBackStackEntry?.destination?.route?.substringBefore("?")

    val showBottomBar = currentRoute != Routes.OPPONENT_PICK && currentRoute != Routes.HELP



    Scaffold(

        containerColor = MaterialTheme.colorScheme.background,

        bottomBar = {

            if (showBottomBar) {

                NavigationBar(

                    containerColor = DarkSurface,

                    tonalElevation = NavigationBarDefaults.Elevation,

                ) {

                    val currentDestination = navBackStackEntry?.destination

                    navItems.forEach { item ->

                        val selected = currentDestination?.hierarchy?.any { dest ->

                            isTabSelected(dest.route?.substringBefore("?"), item.route)

                        } == true

                        NavigationBarItem(

                            icon = { Icon(item.icon, contentDescription = null) },

                            label = { Text(stringResource(item.labelRes)) },

                            selected = selected,

                            colors = NavigationBarItemDefaults.colors(

                                selectedIconColor = AccentRed,

                                selectedTextColor = AccentRed,

                                indicatorColor = AccentRed.copy(alpha = 0.18f),

                            ),

                            onClick = {

                                navController.navigate(item.route) {

                                    popUpTo(navController.graph.findStartDestination().id) {

                                        saveState = true

                                    }

                                    launchSingleTop = true

                                    restoreState = true

                                }

                            },

                        )

                    }

                }

            }

        },

    ) { innerPadding ->

        NavHost(

            navController = navController,

            startDestination = Routes.MATCH,

            modifier = Modifier.padding(innerPadding),

        ) {

            composable(Routes.MATCH) {

                val vm: MatchViewModel = viewModel(

                    factory = MatchViewModel.factory(container),

                )

                MatchScreen(

                    viewModel = vm,

                    onPickOpponent = {

                        navController.navigate(Routes.OPPONENT_PICK) {

                            launchSingleTop = true

                        }

                    },

                )

            }

            composable(Routes.OPPONENT) { entry ->

                entry.savedStateHandle["mode"] = "manage"

                val vm: OpponentViewModel = viewModel(

                    factory = OpponentViewModel.factory(container, entry.savedStateHandle),

                )

                OpponentScreen(

                    viewModel = vm,

                    onNavigateToAnalysis = { id ->

                        container.analysisSelectionStore.select(id)

                        navController.navigate(Routes.ANALYSIS) {

                            popUpTo(navController.graph.findStartDestination().id) {

                                saveState = true

                            }

                            launchSingleTop = true

                            restoreState = true

                        }

                    },

                )

            }

            composable(Routes.OPPONENT_PICK) { entry ->

                entry.savedStateHandle["mode"] = "pick"

                val vm: OpponentViewModel = viewModel(

                    factory = OpponentViewModel.factory(container, entry.savedStateHandle),

                )

                OpponentScreen(

                    viewModel = vm,

                    onNavigateToAnalysis = { id ->

                        container.analysisSelectionStore.select(id)

                        navController.navigate(Routes.ANALYSIS) {

                            launchSingleTop = true

                        }

                    },

                    onPickConfirmed = { navController.popBackStack() },

                )

            }

            composable(Routes.STRATEGY) {

                val vm: StrategyViewModel = viewModel(

                    factory = StrategyViewModel.factory(container),

                )

                StrategyScreen(viewModel = vm)

            }

            composable(Routes.ANALYSIS) {

                val vm: AnalysisViewModel = viewModel(

                    factory = AnalysisViewModel.factory(container),

                )

                AnalysisScreen(viewModel = vm)

            }

            composable(Routes.SETTINGS) {

                val vm: SettingsViewModel = viewModel(

                    factory = SettingsViewModel.factory(container),

                )

                SettingsScreen(

                    viewModel = vm,

                    onOpenHelp = {

                        navController.navigate(Routes.HELP) {

                            launchSingleTop = true

                        }

                    },

                )

            }

            composable(Routes.HELP) {

                HelpScreen(onBack = { navController.popBackStack() })

            }

        }

    }

}


