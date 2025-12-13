package com.example.bystudents4students.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bystudents4students.ui.my_profile.MyProfileScreen
import com.example.bystudents4students.ui.blocked_users.BlockedUsersScreen
import com.example.bystudents4students.ui.blocked_users.USER_ID_ARG
import com.example.bystudents4students.ui.meeting_history.HistoryScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = AppDestinations.MY_PROFILE_ROUTE
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // 1. Ruta za Moj Profil
        composable(AppDestinations.MY_PROFILE_ROUTE) {
            MyProfileScreen(
                onNavigateToBlockedUsers = { userId ->
                    navController.navigate(AppDestinations.blockedUsersRouteWithArg(userId))
                },
                onNavigateToHistory = { userId ->
                    navController.navigate(AppDestinations.meetingHistoryRouteWithArg(userId))
                }
            )
        }

        composable(
            route = AppDestinations.BLOCKED_USERS_ROUTE,
            arguments = listOf(navArgument(USER_ID_ARG) { type = NavType.IntType })
        ) {
            BlockedUsersScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = AppDestinations.MEETING_HISTORY_ROUTE,
            arguments = listOf(navArgument(USER_ID_ARG) { type = NavType.IntType })
        ) {
            HistoryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ... ostale rute (Početna, Poruke, Kreiraj)
    }
}