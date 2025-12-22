package com.example.bystudents4students.ui.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.FilterRequest
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    val filters: StateFlow<FilterRequest?> =
        savedStateHandle.getStateFlow("filters", null)

    fun loadRecommendedUsers(userId: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            try {
                val users = userRepository.getRecommendedUsers(userId)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        recommendedUsers = users
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message
                            ?: "Greška pri učitavanju preporučenih korisnika"
                    )
                }
            }
        }
    }

    fun loadFilteredRecommendedUsers(
        userId: Int,
        filters: FilterRequest
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            try {
                val users =
                    userRepository.getFilteredRecommendedUsers(userId, filters)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        recommendedUsers = users
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Greška pri filtriranju"
                    )
                }
            }
        }
    }
}
