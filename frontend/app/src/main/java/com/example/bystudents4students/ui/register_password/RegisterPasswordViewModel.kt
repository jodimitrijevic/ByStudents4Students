package com.example.bystudents4students.ui.register_password

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.UserCreateRequest
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class RegisterPasswordViewModel {
    class RegisterPasswordViewModel @Inject constructor(
        private val userRepository: UserRepository
    ) : ViewModel() {

        private val _uiState = MutableStateFlow(RegisterPasswordUiState())
        val uiState: StateFlow<RegisterPasswordUiState> = _uiState

        lateinit var email: String   // postavlja se iz navigacije

        fun onPasswordChange(value: String) {
            _uiState.update { it.copy(password = value) }
        }

        fun onConfirmPasswordChange(value: String) {
            _uiState.update { it.copy(confirmPassword = value) }
        }

        fun register() {
            val state = _uiState.value

            if (state.password.length < 8) {
                _uiState.update {
                    it.copy(errorMessage = "Lozinka mora imati najmanje 8 karaktera")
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
                    UserCreateRequest(
                        email = email,
                        passwordHash = state.password
                    )
                )

                result.fold(
                    onSuccess = {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Registracija uspešna"
                            )
                        }
                    },
                    onFailure = { e ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = e.message ?: "Greška prilikom registracije"
                            )
                        }
                    }
                )
            }
        }
    }
}