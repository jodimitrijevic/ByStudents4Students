package com.example.bystudents4students.ui.meeting_details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.data.repository.UserRepository
import com.example.bystudents4students.ui.navigation.MEETING_ID_ARG
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val meetingRepository: MeetingRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val meetingId: Int = checkNotNull(savedStateHandle[MEETING_ID_ARG])

    private val _uiState = MutableStateFlow(DetailsUiState(isLoading = true))
    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()

    init {
        loadMeetingDetails()
    }

    private fun loadMeetingDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val details = meetingRepository.getMeetingDetails(meetingId)
                _uiState.update { it.copy(meetingDetails = details, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Greška pri učitavanju detalja: ${e.message}"
                    )
                }
            }
        }
    }
}