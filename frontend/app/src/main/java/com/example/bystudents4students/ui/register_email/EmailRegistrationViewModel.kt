package com.example.bystudents4students.ui.register_email
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.EmailRequest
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
                                errorMessage = "Uneti mejl mora biti akademski."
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
    fun checkEmail (onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, successMessage = null, errorMessage = null) }
            try{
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
                        val rawMessage = e.message ?: ""

                        val cleanMessage = try {
                            val jsonObject = org.json.JSONObject(rawMessage)
                            jsonObject.getString("message")
                        } catch (ex: Exception) {
                            if (rawMessage.isNotEmpty()) rawMessage else "Došlo je do greške."
                        }
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = cleanMessage
                            )
                        }
                    }
                )
            }
            catch (e: Exception)
            {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "velika greska"
                    )
                }
            }
        }
    }
}

