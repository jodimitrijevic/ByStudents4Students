package com.example.bystudents4students.ui.home

import com.example.bystudents4students.data.model.RecommendedMeetingDto
import com.example.bystudents4students.data.model.RecommendedUser
import com.example.bystudents4students.data.model.UserProfile

data class HomeUiState(
    val isLoadingUsers: Boolean = false,
    val isLoadingMeetings: Boolean = false,
    val recommendedUsers: List<RecommendedUser> = emptyList(),
    val recommendedMeetings: List<RecommendedMeetingDto> = emptyList(),
    val errorMessage: String? = null,
    val currentUser: UserProfile? = null,
    val activeTab: HomeTab = HomeTab.RECOMMENDED
)
