package com.example.bystudents4students.ui.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState
    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun login(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val email = _uiState.value.email
                val password = _uiState.value.password

                // Validate inputs
                if (email.isBlank() || password.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Email i lozinka su obavezni"
                        )
                    }
                    return@launch
                }

                Log.d("LoginViewModel", "Attempting login for email: $email")
                val result = userRepository.login(email, password)

                result.fold(
                    onSuccess = { tokenResponse ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                        Log.d("LoginViewModel", "Login successful")
                        onSuccess()
                    },
                    onFailure = { e ->
                        val rawError = e.message ?: ""
                        Log.d("LoginViewModel", "Raw error message: $rawError")

                        val isBannedError = rawError.contains("403") ||
                                rawError.contains("BANNED") ||
                                rawError.contains("banovan", ignoreCase = true)

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isBanned = isBannedError,
                                errorMessage = when {
                                    isBannedError -> "Vaš nalog je banovan."
                                    rawError.contains("401") -> "Pogrešan email ili lozinka"
                                    else -> "Vaš nalog je banovan."
                                }
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Greška pri prijavljivanju. Pokušajte ponovo."
                    )
                }
                Log.e("LoginViewModel", "Login exception", e)
            }
        }
    }
}