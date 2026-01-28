package com.example.bystudents4students.ui.register_email
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.EmailRequest
import com.example.bystudents4students.data.model.UserStatusResponse
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmailRegistrationViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EmailRegistrationUiState())
    val uiState: StateFlow<EmailRegistrationUiState> = _uiState

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value) }
    }

    fun sendActivationEmail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, successMessage = null, errorMessage = null) }

            try {
                val emailRequest =  _uiState.value.email
                Log.d("EmailRegistrationVM", "EmailRequest: $emailRequest")
                val result = userRepository.registerEmail(emailRequest)

                result.fold(
                    onSuccess = { msg ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                successMessage = msg,
                                errorMessage = null
                            )
                        }
                    },
                    onFailure = { e ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = e.message ?: "Neuspešna registracija"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "ovde javlja gresku"
                    )
                }
            }
        }
    }


    private suspend fun sendActivationEmailInternal() {
        try {
            val emailRequest = _uiState.value.email
            Log.d("EmailRegistrationVM", "EmailRequest: $emailRequest")
            val result = userRepository.registerEmail(emailRequest)

            result.fold(
                onSuccess = { msg ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = msg,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Uneti mejl mora biti akademski."
                        )
                    }
                }
            )
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Došlo je do greške: ${e.localizedMessage}"
                )
            }
        }
    }

    // PROVERITI

    //fun checkEmail(onSuccess: () -> Unit) {
    fun checkEmailWithStatus(onNavigationReady: (UserStatusResponse) -> Unit) {
        if (_uiState.value.email.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email ne može biti prazan") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, successMessage = null, errorMessage = null) }
            try {
                val email = _uiState.value.email

                val result = userRepository.checkEmailWithStatus(email)

                result.fold(
                    onSuccess = { response ->
                        _uiState.update { it.copy(isLoading = false) }
                        onNavigationReady(response)
                    },
                    onFailure = { e ->
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = e.message)
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Došlo je do greške.")
                }
            }
        }
    }


    fun checkEmail (onNavigationReady: (String) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, successMessage = null, errorMessage = null) }

            val banCheckResult = userRepository.checkEmailBlocked(_uiState.value.email)

            banCheckResult.fold(
                onSuccess = { banCheck ->
                    if (banCheck.isEmailBlocked) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Ovaj email je blokiran. ${banCheck.reason ?: "Kontaktirajte podršku."}",
                                successMessage = null
                            )
                        }
                        return@launch
                    }

                    onNavigationReady("Ovaj email je blokiran.")
                },
                onFailure = { e ->
                    Log.e("EmailRegistrationVM", "Error checking ban status: ${e.message}")
                    onNavigationReady("Ovaj email je blokiran.")
                }
            )
        }
    }

    // PROVERITI

    private suspend fun checkEmailInternal(onSuccess: () -> Unit) {
        try {
            val emailRequest = _uiState.value.email
            val result = userRepository.checkEmail(emailRequest)

            result.fold(
                onSuccess = { msg ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = msg,
                            errorMessage = null
                        )
                    }
                    onSuccess()
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Morate aktivirati email nalog."
                        )
                    }
                }
            )
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Velika greška: ${e.localizedMessage}"
                )
            }
        }
    }
}

