package com.example.bystudents4students.ui.navigation

import androidx.navigation.NavType
object AppDestinations {
    const val MY_PROFILE_ROUTE = "my_profile"
    const val BLOCKED_USERS_ROUTE = "blocked_users_route/{userId}"
    fun blockedUsersRouteWithArg(userId: Int) = "blocked_users_route/$userId"
    const val MEETING_HISTORY_ROUTE = "meeting_history_route/{userId}"
    fun meetingHistoryRouteWithArg(userId: Int) = "meeting_history_route/$userId"
    const val MEETING_DETAILS_ROUTE = "meeting_details_route/{meetingId}"
    fun meetingDetailsRouteWithArg(meetingId: Int) = "meeting_details_route/$meetingId"
    const val MEETING_STATISTICS_ROUTE = "meeting_statistics_route/{userId}"
    fun meetingStatisticsRouteWithArg(userId: Int) = "meeting_statistics_route/$userId"
    const val ACTIVE_MEETINGS_ROUTE = "active_meetings_route/{userId}"
    fun activeMeetingsRouteWithArg(userId: Int) = "active_meetings_route/$userId"
    const val HOME_ROUTE = "home"
    const val FILTER_ROUTE = "filter"
    fun userProfileRouteWithArg(userId: Int) = "userProfile/$userId"   
    const val USER_PROFILE_ROUTE = "userProfile/{userId}"
    const val CREATE_MEETING_ROUTE = "create_meeting"
    const val EDIT_MEETING_ROUTE = "edit_meeting_route/{meetingId}"
    fun editMeetingRouteWithArg(meetingId: Int) =
        "edit_meeting_route/$meetingId"
}
const val MEETING_ID_ARG = "meetingId"