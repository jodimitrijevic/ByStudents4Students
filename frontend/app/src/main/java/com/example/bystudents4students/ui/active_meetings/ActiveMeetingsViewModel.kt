package com.example.bystudents4students.ui.active_meetings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.ActiveMeeting
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import java.text.SimpleDateFormat
import androidx.lifecycle.SavedStateHandle
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.ui.blocked_users.USER_ID_ARG
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@HiltViewModel
class ActiveMeetingsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val meetingRepository: MeetingRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val currentUserId: Int = checkNotNull(savedStateHandle[USER_ID_ARG])

    private val _uiState = MutableStateFlow(ActiveMeetingsUiState(isLoading = true))
    val uiState: StateFlow<ActiveMeetingsUiState> = _uiState.asStateFlow()
    val filteredMeetings: StateFlow<List<ActiveMeeting>> = _uiState.map { state ->
        state.allMeetings.filter { meeting ->
            when (state.selectedType) {
                MeetingType.PRIVATE -> meeting.type.equals("Privatni sastanak", ignoreCase = true)
                MeetingType.PUBLIC -> meeting.type.equals("Javni sastanak", ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    init {
        loadActiveMeetings()
    }

    private fun loadActiveMeetings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val futureMeetingsDetails: List<MeetingHistoryDetails> = meetingRepository.getActiveMeetings(currentUserId)
                val activeMeetings = futureMeetingsDetails
                    .map { details ->
                        ActiveMeeting(
                            id = details.id,
                            title = details.title,
                            type = details.type,
                            subject = details.subject
                        )
                    }
                _uiState.update {
                    it.copy(
                        allMeetings = activeMeetings,
                        isLoading = false,
                        selectedType = MeetingType.PRIVATE
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Greška pri učitavanju aktivnih sastanaka: ${e.message}"
                    )
                }
            }
        }
    }

    fun onTypeSelected(type: MeetingType) {
        _uiState.update { it.copy(selectedType = type) }
    }
}