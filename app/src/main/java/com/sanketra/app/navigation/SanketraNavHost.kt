package com.sanketra.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sanketra.app.ui.screens.home.HomeScreen
import com.sanketra.app.ui.screens.status.PrototypeStatusScreen

/**
 * Root navigation graph for SANKETRA.
 */
@Composable
fun SanketraNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = SanketraRoute.Home.route
    ) {
        composable(route = SanketraRoute.Home.route) {
            HomeScreen(
                onOpenPrototypeStatus = {
                    navController.navigate(SanketraRoute.PrototypeStatus.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = SanketraRoute.PrototypeStatus.route) {
            PrototypeStatusScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
