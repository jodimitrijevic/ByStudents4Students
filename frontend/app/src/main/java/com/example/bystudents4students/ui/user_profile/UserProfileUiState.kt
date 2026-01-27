package com.example.bystudents4students.ui.user_profile

import com.example.bystudents4students.data.model.UserProfile

data class UserProfileUiState(
    val userProfile: UserProfile? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val blockedUserIds: Set<Int> = emptySet(),
    val isReporting: Boolean = false
)