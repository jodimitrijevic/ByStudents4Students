package com.example.bystudents4students.ui.navigation

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.ui.active_meetings.ActiveMeetingsScreen
import com.example.bystudents4students.ui.blocked_users.BlockedUsersScreen
import com.example.bystudents4students.ui.blocked_users.USER_ID_ARG
import com.example.bystudents4students.ui.chat.ChatScreen
import com.example.bystudents4students.ui.chatList.ChatListScreen
import com.example.bystudents4students.ui.filter_page.FilterScreen
import com.example.bystudents4students.ui.filter_page.SharedFilterViewModel
import com.example.bystudents4students.ui.home.HomeScreen
import com.example.bystudents4students.ui.login.LoginScreen
import com.example.bystudents4students.ui.meeting_creation.CreateMeetingScreen
import com.example.bystudents4students.ui.meeting_details.PastMeetingDetailsScreen
import com.example.bystudents4students.ui.meeting_details.PastMeetingDetailsViewModel
import com.example.bystudents4students.ui.meeting_details.MeetingDetailsScreen
import com.example.bystudents4students.ui.meeting_filter.MeetingFilterScreen
import com.example.bystudents4students.ui.meeting_filter.SharedMeetingFilterViewModel
import com.example.bystudents4students.ui.meeting_history.HistoryScreen
import com.example.bystudents4students.ui.meeting_statistics.StatisticsScreen
import com.example.bystudents4students.ui.meeting_update.EditMeetingScreen
import com.example.bystudents4students.ui.my_profile.MyProfileScreen
import com.example.bystudents4students.ui.notifications.NotificationsScreen
import com.example.bystudents4students.ui.profile_creation.ProfileCreationScreen
import com.example.bystudents4students.ui.register_email.EmailRegistrationScreen
import com.example.bystudents4students.ui.register_password.RegisterPasswordScreen
import com.example.bystudents4students.ui.start_page.StartScreen
import com.example.bystudents4students.ui.user_profile.UserProfileScreen
import com.example.bystudents4students.ui.user_profile.UserProfileViewModel
import com.example.bystudents4students.ui.map.MapScreen
import com.example.bystudents4students.ui.recommended_users.RecommendUsersScreen
import com.example.bystudents4students.ui.meeting_update.ManageParticipantsScreen

@SuppressLint("UnrememberedGetBackStackEntry")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String,
    tokenManager: TokenManager
) {
    LaunchedEffect(Unit) {
        Log.d("AUTH_DEBUG", "Navigiram na start nakon logout signala")
        tokenManager.logoutEvent.collect {
            if (navController.currentDestination?.route != "start") {
                navController.navigate("start") {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                    restoreState = false
                }
            }
        }
    }
    val sharedFilterViewModel: SharedFilterViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable("start"){
            StartScreen(navController = navController)
        }
        composable("login") {
            LoginScreen(navController = navController)
        }

        composable("emailRegistration") {
            EmailRegistrationScreen(navController = navController)
        }

        composable(
            route = "registerPassword/{email}",
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val email = backStackEntry.arguments!!.getString("email")!!
            RegisterPasswordScreen(
                email = email,
                navController = navController,
                onSuccess = { response ->
                    navController.navigate(
                        "profileCreation/${response.id}/${response.facultyId}/${response.universityId}"
                    ) {
                        popUpTo("emailRegistration") { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = "profileCreation/{userId}/{facultyId}/{universityId}",
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("facultyId") { type = NavType.IntType },
                navArgument("universityId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: 0
            val facultyId = backStackEntry.arguments?.getInt("facultyId") ?: 0
            val universityId = backStackEntry.arguments?.getInt("universityId") ?: 0

            ProfileCreationScreen(
                userId = userId,
                facultyId = facultyId,
                universityId = universityId,
                navController = navController
            )
        }

        composable(AppDestinations.HOME_ROUTE) { backStackEntry ->
            val sharedMeetingFilterViewModel: SharedMeetingFilterViewModel = hiltViewModel(backStackEntry)

            HomeScreen(
                sharedFilterViewModel = sharedFilterViewModel,
                sharedMeetingFilterViewModel = sharedMeetingFilterViewModel,
                navController = navController,
                onUserClick = { userId ->
                    navController.navigate(AppDestinations.userProfileRouteWithArg(userId))
                }
            )
        }

        composable(AppDestinations.FILTER_ROUTE) { backStackEntry ->
            FilterScreen(
                navController = navController,
                sharedFilterViewModel = sharedFilterViewModel
            )
        }

        composable(
            route = "${AppDestinations.MAP_ROUTE}?isInviteMode={isInviteMode}&meetingId={meetingId}&activityTypeId={activityTypeId}&interestId={interestId}&gender={gender}&maxParticipants={maxParticipants}",
            arguments = listOf(
                navArgument("isInviteMode") {
                    type = NavType.BoolType
                    defaultValue = false
                },
                navArgument("meetingId") {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument("activityTypeId") {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument("interestId") {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument("gender") {
                    type = NavType.StringType
                    defaultValue = "Svi"
                },
                navArgument("maxParticipants") {
                    type = NavType.IntType
                    defaultValue = 2
                }
            )
        ) { backStackEntry ->
            val isInviteMode = backStackEntry.arguments?.getBoolean("isInviteMode") ?: false
            val meetingId = backStackEntry.arguments?.getInt("meetingId")?.takeIf { it != -1 }
            val activityTypeId = backStackEntry.arguments?.getInt("activityTypeId") ?: -1
            val interestId = backStackEntry.arguments?.getInt("interestId") ?: -1
            val gender = backStackEntry.arguments?.getString("gender") ?: "Svi"
            val maxParticipants = backStackEntry.arguments?.getInt("maxParticipants") ?: 2

            MapScreen(
                navController = navController,
                sharedFilterViewModel = sharedFilterViewModel,
                onUserClick = { userId ->
                    navController.navigate(
                        AppDestinations.userProfileRouteWithArg(userId)
                    )
                },
                isInviteMode = isInviteMode,
                meetingId = meetingId,
                activityTypeId = activityTypeId,
                interestId = interestId,
                gender = gender,
                maxParticipants = maxParticipants
            )
        }

        composable(AppDestinations.CHAT_LIST_ROUTE) {
            ChatListScreen(
                onChatClick = { meetingId ->
                    navController.navigate(
                        AppDestinations.chatRouteWithArg(meetingId)
                    )
                }, navController = navController
            )
        }
        composable(
            route = "chat/{meetingId}",
            arguments = listOf(
                navArgument("meetingId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val meetingId = backStackEntry.arguments?.getInt("meetingId") ?: 0
            Log.d("Navigacija", "Ulazim u chat sa ID: $meetingId") // Dodaj ovaj log
            ChatScreen(
                meetingId = meetingId,
                onBackClick = { navController.popBackStack() },
                tokenManager = tokenManager,
                navController = navController
            )
        }

        composable(AppDestinations.CREATE_MEETING_ROUTE) {
            CreateMeetingScreen(
                navController = navController
            )
        }

        composable(AppDestinations.MY_PROFILE_ROUTE) {
            MyProfileScreen(
                navController = navController,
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
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { navBackStackEntry ->

            val viewModel: UserProfileViewModel = hiltViewModel(navBackStackEntry)

            UserProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = viewModel,
                navController = navController
            )
        }

        composable(
            route = AppDestinations.ACTIVE_MEETINGS_ROUTE,
            arguments = listOf(navArgument(USER_ID_ARG) { type = NavType.IntType })
        ) {
            ActiveMeetingsScreen(
                navController = navController,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetails = { meetingId ->
                    navController.navigate(
                        AppDestinations.activeMeetingDetailsRouteWithArg(meetingId)
                    )
                }
            )
        }

        composable(
            route = AppDestinations.ACTIVE_MEETING_DETAILS_ROUTE,
            arguments = listOf(
                navArgument(MEETING_ID_ARG) { type = NavType.IntType },
                navArgument("fromNotification") {
                    type = NavType.BoolType
                    defaultValue = false
                },
                navArgument("notificationId") { type = NavType.IntType; defaultValue = -1 }
            )
        ) { backStackEntry ->
            val fromNotification = backStackEntry.arguments?.getBoolean("fromNotification") ?: false
            val notificationId = backStackEntry.arguments?.getInt("notificationId") ?: -1
            MeetingDetailsScreen(
                navController = navController,
                onNavigateBack = { navController.popBackStack() },
                fromNotification = fromNotification,
                notificationId = notificationId,
                onEditClick = { meetingId ->
                    navController.navigate(AppDestinations.editMeetingRouteWithArg(meetingId))
                },
                onParticipantClick = { userId ->
                    navController.navigate(AppDestinations.userProfileRouteWithArg(userId))
                }
            )
        }

        composable(
            route = AppDestinations.EDIT_MEETING_ROUTE,
            arguments = listOf(
                navArgument(MEETING_ID_ARG) { type = NavType.IntType }
            )
        ) { backStackEntry ->

            val meetingId =
                backStackEntry.arguments!!.getInt(MEETING_ID_ARG)

            EditMeetingScreen(
                navController = navController,
                meetingId = meetingId
            )
        }

        composable(
            route = AppDestinations.PAST_MEETING_DETAILS_ROUTE,
            arguments = listOf(navArgument(MEETING_ID_ARG) { type = NavType.IntType })
        ) { backStackEntry ->

            val viewModel: PastMeetingDetailsViewModel =
                hiltViewModel(backStackEntry)

            PastMeetingDetailsScreen(
                viewModel = viewModel,
                navController = navController,
                onNavigateBack = { navController.popBackStack() }
            )
        }


        composable(
            route = AppDestinations.MEETING_STATISTICS_ROUTE,
            arguments = listOf(navArgument(USER_ID_ARG) { type = NavType.IntType })
        ) {
            StatisticsScreen(
                navController = navController,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = AppDestinations.BLOCKED_USERS_ROUTE,
            arguments = listOf(navArgument(USER_ID_ARG) { type = NavType.IntType })
        ) {
            BlockedUsersScreen(
                navController = navController,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = AppDestinations.MEETING_HISTORY_ROUTE,
            arguments = listOf(navArgument(USER_ID_ARG) { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt(USER_ID_ARG) ?: 0

            HistoryScreen(
                navController = navController,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetails = { meetingId ->
                    navController.navigate(
                        AppDestinations.pastMeetingDetailsRouteWithArg(meetingId)
                    )
                },
                onNavigateToStatistics = {
                    navController.navigate(
                        AppDestinations.meetingStatisticsRouteWithArg(userId)
                    )
                }
            )
        }
        composable("notifications") {
            NotificationsScreen (
                navController = navController,
                onNavigateBack = { navController.popBackStack() },
                onViewMeeting = { meetingId,notificationId ->
                    navController.navigate(
                        AppDestinations.activeMeetingDetailsRouteWithArg(
                            meetingId = meetingId,
                            fromNotification = true,
                            notificationId = notificationId
                        )
                    )
                }
            )
        }

        composable(AppDestinations.MEETING_FILTER_ROUTE) { backStackEntry ->
            val homeBackStackEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AppDestinations.HOME_ROUTE)
            }
            val sharedMeetingFilterViewModel: SharedMeetingFilterViewModel = hiltViewModel(homeBackStackEntry)

            MeetingFilterScreen(
                navController = navController,
                sharedMeetingFilterViewModel = sharedMeetingFilterViewModel
            )
        }
        composable(
            route = AppDestinations.RECOMMEND_USERS_ROUTE,
            arguments = listOf(
                navArgument("meetingId") { type = NavType.IntType },
                navArgument("activityTypeId") { type = NavType.IntType },
                navArgument("interestId") { type = NavType.IntType },
                navArgument("gender") { type = NavType.StringType },
                navArgument("maxParticipants") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val meetingId = backStackEntry.arguments?.getInt("meetingId") ?: 0
            val activityTypeId = backStackEntry.arguments?.getInt("activityTypeId") ?: 0
            val interestId = backStackEntry.arguments?.getInt("interestId") ?: 0
            val gender = backStackEntry.arguments?.getString("gender") ?: "Svi"
            val maxParticipants = backStackEntry.arguments?.getInt("maxParticipants") ?: 2

            RecommendUsersScreen(
                navController = navController,
                meetingId = meetingId,
                activityTypeId = activityTypeId,
                interestId = interestId,
                gender = gender,
                maxParticipants = maxParticipants,
                sharedFilterViewModel = sharedFilterViewModel
            )
        }

        composable(
            route = AppDestinations.MANAGE_PARTICIPANTS_ROUTE,
            arguments = listOf(navArgument("meetingId") { type = NavType.IntType })
        ) { backStackEntry ->
            val meetingId = backStackEntry.arguments?.getInt("meetingId") ?: 0
            ManageParticipantsScreen(
                meetingId = meetingId,
                navController = navController
            )
        }
    }
}