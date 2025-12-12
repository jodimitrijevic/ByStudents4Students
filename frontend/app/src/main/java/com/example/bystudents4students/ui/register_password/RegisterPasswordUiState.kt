package com.example.bystudents4students.ui.register_password

data class RegisterPasswordUiState (
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)