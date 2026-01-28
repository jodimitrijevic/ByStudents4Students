package com.example.bystudents4students.ui.user_profile

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val tokenManager: TokenManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserProfileUiState())
    val uiState: StateFlow<UserProfileUiState> = _uiState

    private val _blockUserResult = MutableStateFlow<Result<Unit>?>(null)
    val blockUserResult: StateFlow<Result<Unit>?> = _blockUserResult

    private val _reportResult = MutableStateFlow<ReportResult?>(null)
    val reportResult: StateFlow<ReportResult?> = _reportResult

    init {
        val profileUserId = savedStateHandle.get<Int>("userId") ?: 0
        val currentUserId = tokenManager.getUserId()

        if (profileUserId != 0) {
            loadUserProfile(profileUserId)
        }
        if (currentUserId != 0) {
            loadBlockedUsers(currentUserId)
        }
    }

    fun loadUserProfile(userId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val profile = userRepository.getUserProfile(userId)
                _uiState.update { it.copy(userProfile = profile, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage) }
            }
        }
    }

    fun loadBlockedUsers(currentUserId: Int) {
        viewModelScope.launch {
            try {
                val result = userRepository.getBlockedUsers(currentUserId)
                result.onSuccess { blockedUsers ->
                    val blockedIds = blockedUsers.map { it.id }.toSet()
                    _uiState.update { currentState ->
                        currentState.copy(blockedUserIds = blockedIds, errorMessage = null)
                    }
                }.onFailure { error ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            errorMessage = error.localizedMessage
                                ?: "Greška pri učitavanju blokiranih korisnika"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(errorMessage = e.localizedMessage ?: "Nepoznata greška")
                }
            }
        }
    }

    fun blockUser(blockedUserId: Int) {
        val currentUserId = tokenManager.getUserId()
        if (currentUserId == 0) {
            _blockUserResult.value = Result.failure(Exception("Niste ulogovani"))
            return
        }

        viewModelScope.launch {
            val result = userRepository.blockUser(currentUserId, blockedUserId)
            _blockUserResult.value = result

            if (result.isSuccess) {
                loadBlockedUsers(currentUserId)
            } else {
                Log.e(
                    "UserProfileViewModel",
                    "Failed to block user: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun reportUser(reportedUserId: Int, reason: String, description: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isReporting = true) }

            try {
                val result = userRepository.reportUser(
                    reportedUserId = reportedUserId,
                    reason = reason,
                    description = description
                )

                result.fold(
                    onSuccess = { response ->
                        _reportResult.value = ReportResult(
                            success = true,
                            message = response.message,
                            totalReports = response.totalReports,
                            userBanned = response.userBanned
                        )

                        if (response.userBanned) {
                            _uiState.update { it.copy(userProfile = null) }
                        }
                    },
                    onFailure = { error ->
                        _reportResult.value = ReportResult(
                            success = false,
                            message = error.message ?: "Greška pri prijavljivanju korisnika",
                            totalReports = 0,
                            userBanned = false
                        )
                    }
                )
            } catch (e: Exception) {
                _reportResult.value = ReportResult(
                    success = false,
                    message = "Došlo je do greške: ${e.localizedMessage}",
                    totalReports = 0,
                    userBanned = false
                )
            } finally {
                _uiState.update { it.copy(isReporting = false) }
            }
        }
    }

    fun clearReportResult() {
        _reportResult.value = null
    }


    data class ReportResult(
        val success: Boolean,
        val message: String,
        val totalReports: Int,
        val userBanned: Boolean
    )

    //NE KORISTI SE!!

    fun refreshProfile() {
        val currentUserId = tokenManager.getUserId()
        _uiState.value.userProfile?.id?.let { userId ->
            loadUserProfile(userId)
        }
        if (currentUserId != 0) {
            loadBlockedUsers(currentUserId)
        }
    }
}