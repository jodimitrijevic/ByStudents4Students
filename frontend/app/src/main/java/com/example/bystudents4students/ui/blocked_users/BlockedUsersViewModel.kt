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

private const val CURRENT_USER_ID = 1

data class BlockedUsersUiState(
    val isLoading: Boolean = false,
    val isUnblocking: Boolean = false,
    val blockedUsers: List<BlockedUser> = emptyList(),
    val errorMessage: String? = null,
)

@HiltViewModel
class BlockedUsersViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BlockedUsersUiState())
    val uiState: StateFlow<BlockedUsersUiState> = _uiState

    init {
        loadBlockedUsers()
    }

    fun loadBlockedUsers() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val users = userRepository.getBlockedUsers(CURRENT_USER_ID)
                _uiState.update { it.copy(isLoading = false, blockedUsers = users) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Greška pri dohvatanju liste: ${e.localizedMessage}") }
            }
        }
    }

    fun unblockUser(userId: Int) { // userId je ID korisnika kojeg želimo da odblokiramo (blockedId)
        _uiState.update { it.copy(isUnblocking = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                // POZIV REPOZITORIJUMA:
                userRepository.unblockUser(
                    blockerId = CURRENT_USER_ID, // ID korisnika koji vrši akciju
                    blockedId = userId            // ID korisnika za odblokiranje
                )

                // Ažuriraj lokalnu listu nakon uspešnog API poziva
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