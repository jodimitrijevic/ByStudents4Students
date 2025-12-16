package com.example.bystudents4students.ui.navigation

import android.os.Build
import androidx.annotation.RequiresApi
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
import com.example.bystudents4students.ui.meeting_details.MeetingDetailsScreen
import com.example.bystudents4students.ui.navigation.MEETING_ID_ARG
import com.example.bystudents4students.ui.meeting_statistics.StatisticsScreen
import com.example.bystudents4students.ui.active_meetings.ActiveMeetingsScreen

@RequiresApi(Build.VERSION_CODES.O)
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
                },
                onNavigateToActiveMeetings = { userId ->
                    navController.navigate(AppDestinations.activeMeetingsRouteWithArg(userId))
                }
            )
        }
        composable(
            route = AppDestinations.ACTIVE_MEETINGS_ROUTE,
            arguments = listOf(navArgument(USER_ID_ARG) { type = NavType.IntType })
        ) {
            ActiveMeetingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetails = { meetingId ->
                    navController.navigate(AppDestinations.meetingDetailsRouteWithArg(meetingId))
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
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt(USER_ID_ARG) ?: 0
            HistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetails = { meetingId ->
                    navController.navigate(AppDestinations.meetingDetailsRouteWithArg(meetingId))
                },
                onNavigateToStatistics = {
                    navController.navigate(AppDestinations.meetingStatisticsRouteWithArg(userId))
                }
            )
        }
        composable(
            route = AppDestinations.MEETING_DETAILS_ROUTE,
            arguments = listOf(navArgument(MEETING_ID_ARG) { type = NavType.IntType })
        ) {
            MeetingDetailsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = AppDestinations.MEETING_STATISTICS_ROUTE,
            arguments = listOf(navArgument(USER_ID_ARG) { type = NavType.IntType })
        ) {
            StatisticsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ... ostale rute (Početna, Poruke, Kreiraj)
    }
}