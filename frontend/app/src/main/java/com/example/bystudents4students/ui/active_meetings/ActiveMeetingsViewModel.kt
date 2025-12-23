package com.example.bystudents4students.ui.active_meetings

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.ActiveMeeting
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.data.repository.UserRepository
import com.example.bystudents4students.ui.blocked_users.USER_ID_ARG
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "ActiveMeetingsVM"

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
        val filtered = state.allMeetings.filter { meeting ->
            when (state.selectedType) {
                MeetingType.PRIVATE -> meeting.type.equals("Privatni sastanak", ignoreCase = true)
                MeetingType.PUBLIC -> meeting.type.equals("Javni sastanak", ignoreCase = true)
            }
        }
        Log.d(TAG, "Filtered ${filtered.size} meetings for type ${state.selectedType}")
        filtered
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        Log.d(TAG, "ActiveMeetingsViewModel initialized for userId: $currentUserId")
        loadActiveMeetings()
    }

    private fun loadActiveMeetings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                Log.d(TAG, "Fetching active meetings for user: $currentUserId")
                val futureMeetingsDetails: List<MeetingHistoryDetails> =
                    meetingRepository.getActiveMeetings(currentUserId)

                Log.d(TAG, "Received ${futureMeetingsDetails.size} active meetings from repository")
                futureMeetingsDetails.forEachIndexed { index, details ->
                    Log.d(TAG, "Meeting $index: id=${details.id}, title=${details.title}, type=${details.type}, subject=${details.subject}")
                }

                val activeMeetings = futureMeetingsDetails
                    .map { details ->
                        ActiveMeeting(
                            id = details.id,
                            title = details.title,
                            type = details.type,
                            subject = details.subject
                        )
                    }

                Log.d(TAG, "Mapped to ${activeMeetings.size} ActiveMeeting objects")

                _uiState.update {
                    it.copy(
                        allMeetings = activeMeetings,
                        isLoading = false,
                        selectedType = MeetingType.PRIVATE
                    )
                }

                Log.d(TAG, "Successfully loaded active meetings")
            } catch (e: Exception) {
                Log.e(TAG, "ERROR loading active meetings: ${e.message}", e)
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
        Log.d(TAG, "Type selected: $type")
        _uiState.update { it.copy(selectedType = type) }
    }
}