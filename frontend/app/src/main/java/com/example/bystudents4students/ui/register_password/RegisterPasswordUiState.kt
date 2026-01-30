package com.example.bystudents4students.ui.register_password

import com.example.bystudents4students.data.model.RegistrationResponse

data class RegisterPasswordUiState (
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null,
    val registrationResponse: RegistrationResponse? = null
)