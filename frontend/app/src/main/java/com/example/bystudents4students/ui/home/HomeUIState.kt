package com.example.bystudents4students.ui.home

import com.example.bystudents4students.data.model.RecommendedUser

data class HomeUiState(
    val isLoading: Boolean = false,
    val recommendedUsers: List<RecommendedUser> = emptyList(),
    val errorMessage: String? = null
)
