package com.example.bystudents4students.ui.recommended_users
import android.util.Log
import com.example.bystudents4students.data.helpers.TokenManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.util.CoilUtils.result
import com.example.bystudents4students.data.model.MeetingUpdateResponse
import com.example.bystudents4students.data.model.appNotification.MeetingInvitationDto
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.data.repository.NotificationRepository
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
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
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecommendedUsersUiState())
    val uiState = _uiState.asStateFlow()

    private var isPrivateMeeting: Boolean = false

    fun loadRecommendedUsers(activityTypeId: Int, gender: String, interestId: Int, meetingId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val currentUserId = tokenManager.getUserId()

                val resultMeeting: Result<MeetingUpdateResponse> =
                    meetingRepository.getMeetingById(meetingId)
                val meeting = resultMeeting.getOrNull()

                if (meeting != null) {
                    isPrivateMeeting = meeting.type == "Privatni sastanak"
                } else {
                    isPrivateMeeting = false
                    Log.e(
                        "VIEWMODEL",
                        "Neuspešno učitavanje sastanka: ${resultMeeting.exceptionOrNull()?.message}"
                    )
                }

                val result = userRepository.getRankedPartners(
                    currentUserId = currentUserId,
                    activityTypeId = activityTypeId,
                    interestId = if (interestId > 0) interestId else null,
                    gender = gender,
                    meetingId = meetingId
                )

                _uiState.update {
                    it.copy(
                        users = result.users,
                        availableSlots = result.availableSlots,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Greška: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun sendJoinRequests(meetingId: Int, userIds: List<Int>, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val currentUserId = tokenManager.getUserId()
                var svePoslate = true

                if (isPrivateMeeting) {
                    val result = meetingRepository.inviteUsers(meetingId, userIds)
                    if (!result.isSuccess) {
                        _uiState.update { it.copy(isLoading = false) }
                        onComplete(false)
                        return@launch
                    }
                }

                userIds.forEach { selectedUserId ->
                    val invitation = MeetingInvitationDto(
                        senderId = currentUserId,
                        receiverId = selectedUserId,
                        meetingId = meetingId
                    )

                    val response = notificationRepository.inviteToMeeting(invitation)
                    if (response.isSuccess && response.getOrDefault(false)) {
                        Log.d("NOTIF_USPEH", "Uspešno upisano u bazu za korisnika: $selectedUserId")
                    } else {
                        svePoslate = false
                        Log.e(
                            "NOTIF_GRESKA",
                            "Baza NIJE upisala za: $selectedUserId. Greška: ${response.exceptionOrNull()?.message}"
                        )
                    }
                }

                _uiState.update { it.copy(isLoading = false) }
                onComplete(svePoslate)

            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false) }
                onComplete(false)
            }
        }
    }
}