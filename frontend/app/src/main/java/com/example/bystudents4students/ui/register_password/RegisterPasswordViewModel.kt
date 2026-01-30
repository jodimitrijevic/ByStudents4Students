package com.example.bystudents4students.ui.register_password

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.PasswordRequest
import com.example.bystudents4students.data.model.RegistrationResponse
import com.example.bystudents4students.data.model.UserCreateRequest
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.Int
import kotlin.String

@HiltViewModel
    class RegisterPasswordViewModel @Inject constructor(
        private val userRepository: UserRepository
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(RegisterPasswordUiState())
        val uiState: StateFlow<RegisterPasswordUiState> = _uiState
        private var email: String? = null
        fun setEmail(value: String) {
            email = value
        }
        fun onPasswordChange(value: String) {
            _uiState.update { it.copy(password = value) }
        }

        fun onConfirmPasswordChange(value: String) {
            _uiState.update { it.copy(confirmPassword = value) }
        }
        private fun isStrong(input: String): Boolean {
            if (input.isBlank()) return false

            val hasUpper = input.any { it.isUpperCase() }
            val hasLower = input.any { it.isLowerCase() }
            val hasDigit = input.any { it.isDigit() }
            val hasSpecial = input.any { !it.isLetterOrDigit() }

            return hasUpper && hasLower && hasDigit && hasSpecial
        }
        fun register() {
            val state = _uiState.value

            val userEmail = email
            if (userEmail.isNullOrBlank()) {
                _uiState.update { it.copy(errorMessage = "Email nije prosleđen") }
                return
            }

            if (state.password.length < 8) {
                _uiState.update {
                    it.copy(errorMessage = "Lozinka mora imati najmanje 8 karaktera")
                }
                return
            }

            if (!isStrong(state.password)) {
                _uiState.update {
                    it.copy(errorMessage = "Lozinka mora sadržati veliko slovo, malo slovo, broj i specijalan karakter")
                }
                return
            }
            if (state.password != state.confirmPassword) {
                _uiState.update {
                    it.copy(errorMessage = "Lozinke se ne poklapaju")
                }
                return
            }

            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }

                val result = userRepository.register(
                    PasswordRequest(
                        Email = userEmail,
                        PasswordHash = state.password
                    )
                )

                result.fold(
                    onSuccess = { response: RegistrationResponse ->
                        Log.d("REGISTER_RESPONSE", response.toString())
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Registracija uspešna",
                                registrationResponse = response

                            )
                        }
                    },
                    onFailure = { e ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Pogrešna email adresa."
                            )
                        }
                    }
                )
            }
        }
    }
