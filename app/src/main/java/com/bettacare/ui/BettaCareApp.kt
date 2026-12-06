package com.bettacare.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.bettacare.data.repository.BettaRepository
import com.bettacare.telemetry.BettaTelemetry
import com.bettacare.ui.components.BettaBottomNav
import com.bettacare.ui.navigation.Screen
import com.bettacare.ui.screens.*

@Composable
fun BettaCareApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Home.route

    LaunchedEffect(currentRoute) {
        BettaTelemetry.logScreenView(currentRoute)
    }

    val bottomNavRoutes = setOf(
        Screen.Home.route,
        Screen.Explore.route,
        Screen.Education.route,
        Screen.Collection.route
    )

    val showBottomNav = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomNav) {
                BettaBottomNav(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showBottomNav) innerPadding.calculateBottomPadding() else 0.dp)
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(
                        onNavigateToDetail = { fishId ->
                            navController.navigate(Screen.FishDetail.createRoute(fishId))
                        },
                        onNavigateToProfile = {
                            navController.navigate(Screen.Profile.route)
                        }
                    )
                }

                composable(Screen.Explore.route) {
                    ExploreScreen(
                        onNavigateToDetail = { fishId ->
                            navController.navigate(Screen.FishDetail.createRoute(fishId))
                        }
                    )
                }

                composable(
                    route = Screen.FishDetail.route,
                    arguments = listOf(navArgument("fishId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val fishId = backStackEntry.arguments?.getString("fishId") ?: "nemo_galaxy"
                    FishDetailScreen(
                        fishId = fishId,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Education.route) {
                    EducationScreen()
                }

                composable(Screen.Collection.route) {
                    CollectionScreen(
                        onNavigateToDetail = { fishId ->
                            navController.navigate(Screen.FishDetail.createRoute(fishId))
                        },
                        onNavigateToExplore = {
                            navController.navigate(Screen.Explore.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onRemoveFromCollection = { fish ->
                            BettaRepository.removeFromCollection(fish.id)
                        }
                    )
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
