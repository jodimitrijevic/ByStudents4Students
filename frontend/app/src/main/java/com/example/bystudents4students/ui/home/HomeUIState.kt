package com.example.bystudents4students.ui.home

import com.example.bystudents4students.data.model.RecommendedUser

data class HomeUIState(
    val users: List<RecommendedUser> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedTab: HomeTab = HomeTab.RECOMMENDED
)
