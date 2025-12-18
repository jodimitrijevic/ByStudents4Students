package com.example.bystudents4students.ui.home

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
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository 
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUIState())
    val uiState: StateFlow<HomeUIState> = _uiState

    fun loadRecommendedUsers(userId: Int){
        viewModelScope.launch{
            _uiState.update{ it.copy(isLoading = true)}
            try{
                val users = userRepository.getRecommendedUsers(userId)
                _uiState.update{
                    it.copy(users = users, isLoading = false)
                }
            } catch(e: Exception){
                _uiState.update{
                    it.copy(isLoading = false, error = e.localizedMessage)
                }
            }
        }
    }
    fun onTabSelected(tab: HomeTab) {
        _uiState.update {
            it.copy(selectedTab = tab)
        }
    }
}