package com.example.bystudents4students.ui.meeting_details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.data.model.MeetingParticipantDto
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.ui.navigation.MEETING_ID_ARG
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ActiveMeetingDetailsUiState(
    val meetingDetails: MeetingHistoryDetails? = null,
    val participants: List<MeetingParticipantDto> = emptyList(),
    val isLoading: Boolean = false,
    val isParticipantsLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ActiveMeetingDetailsViewModel @Inject constructor(
    private val meetingRepository: MeetingRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val meetingId: Int = checkNotNull(savedStateHandle[MEETING_ID_ARG])

    private val _uiState = MutableStateFlow(ActiveMeetingDetailsUiState(isLoading = true))
    val uiState: StateFlow<ActiveMeetingDetailsUiState> = _uiState

    fun loadMeetingDetails(meetingId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val details = meetingRepository.getMeetingDetails(meetingId)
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
                    _uiState.update {
                        it.copy(
                            participants = result.getOrNull() ?: emptyList(),
                            isParticipantsLoading = false
                        )
                    }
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
}