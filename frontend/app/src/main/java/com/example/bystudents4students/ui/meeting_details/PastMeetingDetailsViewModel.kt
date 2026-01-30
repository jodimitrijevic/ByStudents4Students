package com.example.bystudents4students.ui.meeting_details

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.data.model.MeetingParticipantDto
import com.example.bystudents4students.data.model.Rating.RatingCreateRequest
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.data.repository.RatingRepository
import com.example.bystudents4students.ui.blocked_users.USER_ID_ARG
import com.example.bystudents4students.ui.navigation.MEETING_ID_ARG
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PastMeetingDetailsUiState(
    val meetingDetails: MeetingHistoryDetails? = null,
    val participants: List<MeetingParticipantDto> = emptyList(),
    val userRatings: Map<Int, Triple<Int, Int, Int>> = emptyMap(),
    val isLoading: Boolean = false,
    val isParticipantsLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class PastMeetingDetailsViewModel @Inject constructor(
    private val meetingRepository: MeetingRepository,
    private val ratingRepository: RatingRepository,
    private val tokenManager: TokenManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val currentUserId: Int = tokenManager.getUserId()
    val meetingId: Int = checkNotNull(savedStateHandle[MEETING_ID_ARG])

    private val _uiState = MutableStateFlow(PastMeetingDetailsUiState(isLoading = true))
    val uiState: StateFlow<PastMeetingDetailsUiState> = _uiState

    fun loadMeetingDetails(meetingId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val details = meetingRepository.getMeetingHistoryDetails(meetingId)
                _uiState.update {
                    it.copy(meetingDetails = details, isLoading = false)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Greška pri učitavanju detalja: ${e.message}"
                    )
                }
            }
        }
    }

    fun loadParticipants(meetingId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isParticipantsLoading = true) }
            try {
                val result = meetingRepository.getMeetingParticipants(meetingId)
                if (result.isSuccess) {
                    val participants = result.getOrNull() ?: emptyList()
                    _uiState.update {
                        it.copy(
                            participants = participants,
                            isParticipantsLoading = false
                        )
                    }

                    loadExistingRatings(meetingId, participants)
                } else {
                    _uiState.update {
                        it.copy(
                            isParticipantsLoading = false,
                            errorMessage = "Greška pri učitavanju učesnika"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isParticipantsLoading = false,
                        errorMessage = "Greška: ${e.message}"
                    )
                }
            }
        }
    }

    private fun loadExistingRatings(meetingId: Int, participants: List<MeetingParticipantDto>) {
        viewModelScope.launch {
            val ratings = mutableMapOf<Int, Triple<Int, Int, Int>>()

            participants.forEach { participant ->
                if (participant.userId != currentUserId) {
                    try {
                        val ratingCheck = ratingRepository.checkIfRated(
                            meetingId = meetingId,
                            ratedUserId = participant.userId,
                            raterUserId = currentUserId
                        )

                        if (ratingCheck.hasRated && ratingCheck.existingRating != null) {
                            val existing = ratingCheck.existingRating
                            ratings[participant.userId] = Triple(
                                existing.communicationQuality,
                                existing.accuracyAndReliability,
                                existing.teamWork
                            )
                        }
                    } catch (e: Exception) {
                        Log.e("PastMeetingVM", "Error loading rating for user ${participant.userId}", e)
                    }
                }
            }

            _uiState.update { it.copy(userRatings = ratings) }
        }
    }

    fun submitRating(
        meetingId: Int,
        ratedUserId: Int,
        communicationQuality: Int,
        accuracyAndReliability: Int,
        teamWork: Int
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(successMessage = null, errorMessage = null) }

            try {
                val request = RatingCreateRequest(
                    ratedUserId = ratedUserId,
                    raterUserId = currentUserId,
                    meetingId = meetingId,
                    communicationQuality = communicationQuality,
                    accuracyAndReliability = accuracyAndReliability,
                    teamWork = teamWork
                )

                val result = ratingRepository.submitRating(request)

                if (result.isSuccess) {
                    // Update local state
                    val updatedRatings = _uiState.value.userRatings.toMutableMap()
                    updatedRatings[ratedUserId] = Triple(
                        communicationQuality,
                        accuracyAndReliability,
                        teamWork
                    )

                    _uiState.update {
                        it.copy(
                            userRatings = updatedRatings,
                            successMessage = "Ocena uspešno sačuvana!"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(errorMessage = "Greška pri čuvanju ocene")
                    }
                }
            } catch (e: Exception) {
                Log.e("PastMeetingVM", "Error submitting rating", e)
                _uiState.update {
                    it.copy(errorMessage = "Greška: ${e.message}")
                }
            }
        }
    }
}