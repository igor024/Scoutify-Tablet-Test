package com.frc.scoutify.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object NewScout : Screen("new_scout")
    object EditScout : Screen("edit_scout/{matchId}") {
        fun createRoute(matchId: Long) = "edit_scout/$matchId"
    }
    object ViewData : Screen("view_data")
    object TeamDetails : Screen("team_details/{teamNumber}") {
        fun createRoute(teamNumber: String) = "team_details/$teamNumber"
    }
    object Export : Screen("export")
    object Settings : Screen("settings")
}
