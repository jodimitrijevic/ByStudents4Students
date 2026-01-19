package com.example.bystudents4students.ui.recommended_users
import com.example.bystudents4students.data.helpers.TokenManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecommendedUsersViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val tokenManager: TokenManager,
    private val meetingRepository: MeetingRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecommendedUsersUiState())
    val uiState = _uiState.asStateFlow()

    fun loadRecommendedUsers(activityTypeId: Int, gender: String, interestId: Int, meetingId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val currentUserId = tokenManager.getUserId()

                val genderForApi = gender

                val result = userRepository.getRankedPartners(
                    currentUserId = currentUserId,
                    activityTypeId = activityTypeId,
                    interestId = if (interestId > 0) interestId else null,
                    gender = genderForApi,
                    meetingId = meetingId
                )

                _uiState.update { it.copy(users = result, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Greška: ${e.localizedMessage}") }
            }
        }
    }
    fun sendJoinRequests(meetingId: Int, userIds: List<Int>, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val result = meetingRepository.inviteUsers(meetingId, userIds)

                _uiState.update { it.copy(isLoading = false) }
                onComplete(result.isSuccess)
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false) }
                onComplete(false)
            }
        }
    }
}