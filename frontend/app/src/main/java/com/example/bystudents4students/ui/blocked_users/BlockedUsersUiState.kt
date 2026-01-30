package com.example.bystudents4students.ui.blocked_users

import com.example.bystudents4students.data.model.BlockedUserDto

data class BlockedUsersUiState(
    val isLoading: Boolean = false,
    val blockedUsers: List<BlockedUserDto> = emptyList(),
    val error: String? = null
)
