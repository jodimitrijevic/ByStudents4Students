package com.example.bystudents4students.ui.navigation

import androidx.navigation.NavType

object AppDestinations {
    const val MY_PROFILE_ROUTE = "my_profile"
    const val BLOCKED_USERS_ROUTE = "blocked_users_route/{userId}"
    fun blockedUsersRouteWithArg(userId: Int) = "blocked_users_route/$userId"
    const val MEETING_HISTORY_ROUTE = "meeting_history_route/{userId}"
    fun meetingHistoryRouteWithArg(userId: Int) = "meeting_history_route/$userId"

    const val ACTIVE_MEETING_DETAILS_ROUTE = "active_meeting_details/{meetingId}?fromNotification={fromNotification}&notificationId={notificationId}"
    fun activeMeetingDetailsRouteWithArg(meetingId: Int, fromNotification: Boolean = false, notificationId: Int = -1) =
        "active_meeting_details/$meetingId?fromNotification=$fromNotification&notificationId=$notificationId"

    const val PAST_MEETING_DETAILS_ROUTE = "past_meeting_details/{meetingId}"
    fun pastMeetingDetailsRouteWithArg(meetingId: Int) = "past_meeting_details/$meetingId"
    const val MEETING_STATISTICS_ROUTE = "meeting_statistics_route/{userId}"
    fun meetingStatisticsRouteWithArg(userId: Int) = "meeting_statistics_route/$userId"
    const val ACTIVE_MEETINGS_ROUTE = "active_meetings_route/{userId}"
    fun activeMeetingsRouteWithArg(userId: Int) = "active_meetings_route/$userId"
    const val HOME_ROUTE = "home"
    const val FILTER_ROUTE = "filter"
    const val MAP_ROUTE = "map"

    // NOVO: Funkcija za otvaranje mape u invite mode-u
    fun mapRouteForInvite(
        meetingId: Int,
        activityTypeId: Int,
        interestId: Int,
        gender: String,
        maxParticipants: Int
    ): String {
        return "map?isInviteMode=true&meetingId=$meetingId&activityTypeId=$activityTypeId&interestId=$interestId&gender=$gender&maxParticipants=$maxParticipants"
    }

    fun userProfileRouteWithArg(userId: Int) = "userProfile/$userId"
    const val USER_PROFILE_ROUTE = "userProfile/{userId}"
    const val CREATE_MEETING_ROUTE = "create_meeting"
    const val EDIT_MEETING_ROUTE = "edit_meeting_route/{meetingId}"
    fun editMeetingRouteWithArg(meetingId: Int) =
        "edit_meeting_route/$meetingId"
    const val MEETING_FILTER_ROUTE = "meeting_filter"

    const val CHAT_LIST_ROUTE = "chat_list"
    const val CHAT_ROUTE = "chat/{meetingId}"
    fun chatRouteWithArg(meetingId: Int) = "chat/$meetingId"
    const val RECOMMEND_USERS_ROUTE = "recommend_users/{meetingId}/{activityTypeId}/{interestId}/{gender}/{maxParticipants}"

    fun recommendUsersRouteWithArgs(
        meetingId: Int,
        activityTypeId: Int,
        interestId: Int,
        gender: String,
        maxParticipants: Int
    ): String {
        return "recommend_users/$meetingId/$activityTypeId/$interestId/$gender/$maxParticipants"
    }

    const val MANAGE_PARTICIPANTS_ROUTE = "manage_participants/{meetingId}"
    fun manageParticipantsRouteWithArg(meetingId: Int): String {
        return "manage_participants/$meetingId"
    }

    // Dodaj ovo u AppDestinations objekt
    const val REGISTER_PASSWORD_ROUTE = "registerPassword/{email}"
    fun registerPasswordRouteWithArg(email: String) = "registerPassword/$email"

    const val PROFILE_CREATION_BY_EMAIL_ROUTE = "profileCreationByEmail/{email}"
    fun profileCreationByEmailRouteWithArg(email: String) = "profileCreationByEmail/$email"
}
const val MEETING_ID_ARG = "meetingId"
const val CHAT_MEETING_ID_ARG = "meetingId"
