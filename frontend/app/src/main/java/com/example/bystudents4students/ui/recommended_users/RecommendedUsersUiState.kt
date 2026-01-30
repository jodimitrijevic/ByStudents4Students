package com.example.bystudents4students.ui.recommended_users

import com.example.bystudents4students.data.model.RecommendedUser
data class RecommendedUsersUiState(
    val users: List<RecommendedUser> = emptyList(),
    val availableSlots: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)