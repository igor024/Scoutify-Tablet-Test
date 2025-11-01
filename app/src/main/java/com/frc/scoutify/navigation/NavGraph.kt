package com.frc.scoutify.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.frc.scoutify.data.repository.ScoutifyRepository
import com.frc.scoutify.ui.screens.*
import com.frc.scoutify.ui.viewmodels.AuthState
import com.frc.scoutify.ui.viewmodels.AuthViewModel
import com.frc.scoutify.ui.viewmodels.HomeViewModel
import com.frc.scoutify.ui.viewmodels.ScoutingViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    homeViewModel: HomeViewModel,
    scoutingViewModel: ScoutingViewModel,
    repository: ScoutifyRepository
) {
    val authState by authViewModel.authState.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    val startDestination = when (authState) {
        is AuthState.Authenticated -> Screen.Home.route
        else -> Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Login Screen
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // Home Screen
        composable(Screen.Home.route) {
            HomeScreen(
                homeViewModel = homeViewModel,
                authViewModel = authViewModel,
                currentUser = currentUser,
                onNavigateToNewScout = {
                    navController.navigate(Screen.NewScout.route)
                },
                onNavigateToViewData = {
                    navController.navigate(Screen.ViewData.route)
                },
                onNavigateToExport = {
                    navController.navigate(Screen.Export.route)
                },
                onNavigateToEdit = { matchId ->
                    navController.navigate(Screen.EditScout.createRoute(matchId))
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        // New Scout Entry
        composable(Screen.NewScout.route) {
            ScoutingScreen(
                scoutingViewModel = scoutingViewModel,
                currentUser = currentUser,
                matchId = null,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Edit Scout Entry
        composable(
            route = Screen.EditScout.route,
            arguments = listOf(
                navArgument("matchId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getLong("matchId")
            ScoutingScreen(
                scoutingViewModel = scoutingViewModel,
                currentUser = currentUser,
                matchId = matchId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // View Data Screen
        composable(Screen.ViewData.route) {
            ViewDataScreen(
                repository = repository,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToTeamDetails = { teamNumber ->
                    navController.navigate(Screen.TeamDetails.createRoute(teamNumber))
                },
                onNavigateToEdit = { matchId ->
                    navController.navigate(Screen.EditScout.createRoute(matchId))
                }
            )
        }

        // Team Details Screen
        composable(
            route = Screen.TeamDetails.route,
            arguments = listOf(
                navArgument("teamNumber") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val teamNumber = backStackEntry.arguments?.getString("teamNumber") ?: ""
            TeamDetailsScreen(
                teamNumber = teamNumber,
                repository = repository,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEdit = { matchId ->
                    navController.navigate(Screen.EditScout.createRoute(matchId))
                }
            )
        }

        // Export Screen
        composable(Screen.Export.route) {
            ExportScreen(
                repository = repository,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Settings Screen
        composable(Screen.Settings.route) {
            SettingsScreen(
                currentUser = currentUser,
                repository = repository,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }

    // Handle auth state changes
    if (authState is AuthState.Unauthenticated &&
        navController.currentDestination?.route != Screen.Login.route) {
        navController.navigate(Screen.Login.route) {
            popUpTo(0) { inclusive = true }
        }
    }
}
