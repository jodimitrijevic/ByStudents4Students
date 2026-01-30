package com.example.bystudents4students.ui.meeting_history

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.MeetingHistory
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.ui.active_meetings.MeetingType
import com.example.bystudents4students.ui.blocked_users.USER_ID_ARG
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val SR_LOCALE = Locale("sr", "RS")
private val TAG = "HistoryViewModel"

data class HistoryUiState(
    val allMeetings: List<MeetingHistory> = emptyList(),
    val selectedType: MeetingType = MeetingType.PRIVATE,
    val isLoading: Boolean = false,
    val error: String? = null
)

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val meetingRepository: MeetingRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val currentUserId: Int = savedStateHandle.get<Int>(USER_ID_ARG)
        ?: throw IllegalStateException("User ID argument not provided for HistoryViewModel")

    private val _uiState = MutableStateFlow(HistoryUiState(isLoading = true))
    val uiState: StateFlow<HistoryUiState> = _uiState

    val filteredMeetings: StateFlow<List<MeetingHistory>> = _uiState.map { state ->
        state.allMeetings.filter { meeting ->
            when (state.selectedType) {
                MeetingType.PRIVATE -> meeting.type.equals("Privatni sastanak", ignoreCase = true)
                MeetingType.PUBLIC -> meeting.type.equals("Javni sastanak", ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        Log.d(TAG, "HistoryViewModel initialized for userId: $currentUserId")
        loadMeetingHistory()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun loadMeetingHistory() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                Log.d(TAG, "Fetching meeting history for user: $currentUserId")
                val rawMeetings = meetingRepository.getMeetingHistory(currentUserId)

                Log.d(TAG, "Received ${rawMeetings.size} meetings from repository")

                val formattedMeetings = rawMeetings.map { meeting ->
                    try {
                        val date = try {
                            LocalDate.parse(meeting.date, DateTimeFormatter.ISO_LOCAL_DATE)
                        } catch (e: Exception) {
                            Log.w(TAG, "Failed to parse date '${meeting.date}' with ISO format, trying alternative", e)
                            LocalDate.parse(meeting.date, DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                        }

                        val day = date.dayOfMonth
                        val month = date.month.getDisplayName(TextStyle.FULL, SR_LOCALE)
                        val year = date.year
                        val formattedDate = "$day. $month $year."

                        Log.d(TAG, "Formatted date from '${meeting.date}' to '$formattedDate'")

                        meeting.copy(date = formattedDate)
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to format date for meeting ${meeting.id}: ${meeting.date}", e)
                        meeting
                    }
                }

                Log.d(TAG, "Successfully formatted ${formattedMeetings.size} meetings")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        allMeetings = formattedMeetings,
                        error = null,
                        selectedType = MeetingType.PRIVATE
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "ERROR loading history: ${e.message}", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Greška pri učitavanju istorije: ${e.message}"
                    )
                }
            }
        }
    }

    fun onTypeSelected(type: MeetingType) {
        _uiState.update { it.copy(selectedType = type) }
    }
}