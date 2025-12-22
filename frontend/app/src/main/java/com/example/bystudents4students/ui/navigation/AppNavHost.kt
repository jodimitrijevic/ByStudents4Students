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
import com.example.bystudents4students.ui.meeting_statistics.StatisticsScreen
import com.example.bystudents4students.ui.active_meetings.ActiveMeetingsScreen
import com.example.bystudents4students.ui.home.HomeScreen
import com.example.bystudents4students.ui.user_profile.UserProfileScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import com.example.bystudents4students.ui.filter.FilterScreen
import com.example.bystudents4students.ui.meeting_creation.CreateMeetingScreen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = AppDestinations.HOME_ROUTE
) {
    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {

            composable(AppDestinations.HOME_ROUTE) {
                HomeScreen(
                    onUserClick = { userId ->
                        navController.navigate(
                            AppDestinations.userProfileRouteWithArg(userId)
                        )
                    },
                    onFilterClick = {
                        navController.navigate(AppDestinations.FILTER_ROUTE)
                    }
                )
            }

            composable(AppDestinations.FILTER_ROUTE) {
                FilterScreen(
                    onApplyFilters = { filters ->
                        navController
                            .getBackStackEntry(AppDestinations.HOME_ROUTE)
                            .savedStateHandle
                            .set("filters", filters)

                        navController.popBackStack()
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable("messages") {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Poruke – uskoro")
                }
            }

            composable("create") {
                CreateMeetingScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(AppDestinations.MY_PROFILE_ROUTE) {
                MyProfileScreen(
                    onNavigateToBlockedUsers = { userId ->
                        navController.navigate(
                            AppDestinations.blockedUsersRouteWithArg(userId)
                        )
                    },
                    onNavigateToHistory = { userId ->
                        navController.navigate(
                            AppDestinations.meetingHistoryRouteWithArg(userId)
                        )
                    },
                    onNavigateToActiveMeetings = { userId ->
                        navController.navigate(
                            AppDestinations.activeMeetingsRouteWithArg(userId)
                        )
                    }
                )
            }

            composable(
                route = AppDestinations.USER_PROFILE_ROUTE,
                arguments = listOf(navArgument(USER_ID_ARG) { type = NavType.IntType })
            ) {
                UserProfileScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = AppDestinations.ACTIVE_MEETINGS_ROUTE,
                arguments = listOf(navArgument(USER_ID_ARG) { type = NavType.IntType })
            ) {
                ActiveMeetingsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDetails = { meetingId ->
                        navController.navigate(
                            AppDestinations.meetingDetailsRouteWithArg(meetingId)
                        )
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
                        navController.navigate(
                            AppDestinations.meetingDetailsRouteWithArg(meetingId)
                        )
                    },
                    onNavigateToStatistics = {
                        navController.navigate(
                            AppDestinations.meetingStatisticsRouteWithArg(userId)
                        )
                    }
                )
            }
        }
    }
}
