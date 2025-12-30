package com.example.bystudents4students.ui.blocked_users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.repository.UserRepository
import com.example.bystudents4students.ui.blocked_users.BlockedUsersUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.bystudents4students.data.helpers.TokenManager

const val USER_ID_ARG = "userId"

@HiltViewModel
class BlockedUsersViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(BlockedUsersUiState())
    val uiState: StateFlow<BlockedUsersUiState> = _uiState

    private val userId: Int
        get() = tokenManager.getUserId()

    fun loadBlockedUsers() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            userRepository.getBlockedUsers(userId)
                .onSuccess { users ->
                    _uiState.value = BlockedUsersUiState(
                        blockedUsers = users,
                        error = null,
                        isLoading = false
                    )
                }
                .onFailure {
                    _uiState.value = BlockedUsersUiState(
                        error = "Greška pri učitavanju blokiranih korisnika",
                        isLoading = false
                    )
                }
        }
    }

    fun unblockUser(blockedUserId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(error = null) }
            val result = userRepository.unblockUser(userId, blockedUserId)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            blockedUsers = it.blockedUsers.filter { u -> u.id != blockedUserId },
                            error = null
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(error = "Greška pri odblokiranju: ${e.localizedMessage}") }
                }
            )
        }
    }
}
