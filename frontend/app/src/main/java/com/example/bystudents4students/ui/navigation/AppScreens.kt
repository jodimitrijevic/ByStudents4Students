object AppDestinations {
    const val MY_PROFILE_ROUTE = "my_profile"
    const val BLOCKED_USERS_ROUTE = "blocked_users_route/{userId}"
    const val MEETING_HISTORY_ROUTE = "meeting_history_route/{userId}"
    fun blockedUsersRouteWithArg(userId: Int) = "blocked_users_route/$userId"
    fun meetingHistoryRouteWithArg(userId: Int) = "meeting_history_route/$userId"
}