package com.example.bystudents4students.ui.meeting_history

import androidx.lifecycle.ViewModel
import com.example.bystudents4students.data.model.MeetingHistory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

data class HistoryUiState(
    val meetings: List<MeetingHistory> = emptyList(),
    val isLoading: Boolean = false // Ostavljamo za buduću integraciju sa API-jem
)

@HiltViewModel
class HistoryViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState(meetings = getHardcodedMeetings()))
    val uiState: StateFlow<HistoryUiState> = _uiState

    // Hardkodovani podaci
    private fun getHardcodedMeetings(): List<MeetingHistory> {
        return listOf(
            MeetingHistory(1, "Projekat iz Matematike 2", "Grupni projekat", "12. maj 2023."),
            MeetingHistory(2, "Priprema za ispit iz Diskretne", "Učenje", "01. mart 2023."),
            MeetingHistory(3, "Vežbe iz Operativnih sistema", "Učenje", "20. februar 2023."),
            MeetingHistory(4, "Diskusija o diplomskom radu", "Mentorstvo", "15. januar 2023."),
            MeetingHistory(5, "Brainstorming za startup ideju", "Timski rad", "05. decembar 2022."),
            MeetingHistory(6, "Konsultacije iz Verovatnoće", "Učenje", "28. novembar 2022."),
            MeetingHistory(7, "Završni sastanak: Prezentacija", "Grupni projekat", "10. oktobar 2022.")
        )
    }
}