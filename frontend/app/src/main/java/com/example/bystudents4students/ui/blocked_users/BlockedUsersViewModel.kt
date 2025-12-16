package com.example.bystudents4students.ui.blocked_users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.BlockedUser
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.lifecycle.SavedStateHandle

const val USER_ID_ARG = "userId"

data class BlockedUsersUiState(
    val isLoading: Boolean = false,
    val isUnblocking: Boolean = false,
    val blockedUsers: List<BlockedUser> = emptyList(),
    val errorMessage: String? = null,
)

@HiltViewModel
class BlockedUsersViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val currentUserId: Int = savedStateHandle.get<Int>(USER_ID_ARG)
        ?: throw IllegalStateException("User ID argument not provided for BlockedUsersViewModel")
    private val _uiState = MutableStateFlow(BlockedUsersUiState())
    val uiState: StateFlow<BlockedUsersUiState> = _uiState

    init {
        loadBlockedUsers()
    }

    fun loadBlockedUsers() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val users = userRepository.getBlockedUsers(currentUserId)
                _uiState.update { it.copy(isLoading = false, blockedUsers = users) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Greška pri dohvatanju liste: ${e.localizedMessage}") }
            }
        }
    }

    fun unblockUser(userId: Int) {
        _uiState.update { it.copy(isUnblocking = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                userRepository.unblockUser(
                    blockerId = currentUserId,
                    blockedId = userId
                )

                _uiState.update { currentState ->
                    currentState.copy(
                        isUnblocking = false,
                        blockedUsers = currentState.blockedUsers.filter { it.id != userId }
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isUnblocking = false, errorMessage = "Greška pri odblokiranju: ${e.localizedMessage}")
                }
            }
        }
    }
}