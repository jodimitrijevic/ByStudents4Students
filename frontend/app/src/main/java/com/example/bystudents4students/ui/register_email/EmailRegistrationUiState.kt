package com.example.bystudents4students.ui.register_email

data class EmailRegistrationUiState (
    val email: String = "",
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)