object AppDestinations {
    const val MY_PROFILE_ROUTE = "my_profile"
    const val BLOCKED_USERS_ROUTE = "blocked_users_route/{userId}"
    const val MEETING_HISTORY_ROUTE = "meeting_history_route"
    fun blockedUsersRouteWithArg(userId: Int) = "blocked_users_route/$userId"
    
}