package com.example.bystudents4students.ui.meeting_history

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.MeetingHistory
import com.example.bystudents4students.data.repository.UserRepository
import com.example.bystudents4students.ui.blocked_users.USER_ID_ARG
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val SR_LOCALE = Locale("sr", "RS")
@RequiresApi(Build.VERSION_CODES.O)
private val INPUT_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE // YYYY-MM-DD

data class HistoryUiState(
    val meetings: List<MeetingHistory> = emptyList(),
    val isLoading: Boolean = false // Ostavljamo za buduću integraciju sa API-jem
)

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val userRepository: UserRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val currentUserId: Int = savedStateHandle.get<Int>(USER_ID_ARG)
        ?: throw IllegalStateException("User ID argument not provided for HistoryViewModel")

    private val _uiState = MutableStateFlow(HistoryUiState(isLoading = true))
    val uiState: StateFlow<HistoryUiState> = _uiState

    init {
        loadMeetingHistory()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun loadMeetingHistory() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val rawMeetings = userRepository.getMeetingHistory(currentUserId)

                // Formatiranje datuma
                val formattedMeetings = rawMeetings.map { meeting ->
                    // Pretpostavljamo da server vraća 'YYYY-MM-DD' format unutar stringa
                    val date = LocalDate.parse(meeting.date, INPUT_FORMATTER)

                    val day = date.dayOfMonth
                    val month = date.month.getDisplayName(TextStyle.FULL, SR_LOCALE)
                    val year = date.year

                    val formattedDate = "$day. $month $year."

                    meeting.copy(date = formattedDate) // Ažurirajte DTO sa formatiranim datumom
                }

                _uiState.update { it.copy(isLoading = false, meetings = formattedMeetings) }
            } catch (e: Exception) {
                // Dodajte ErrorMessage u HistoryUiState ako je potrebno
                // Radi jednostavnosti, ovde samo logujemo:
                println("ERROR loading history: ${e.localizedMessage}")
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}