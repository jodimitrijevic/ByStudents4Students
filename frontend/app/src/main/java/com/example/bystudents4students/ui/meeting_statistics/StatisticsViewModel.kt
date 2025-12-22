package com.example.bystudents4students.ui.meeting_statistics

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.repository.UserRepository
import com.example.bystudents4students.ui.blocked_users.USER_ID_ARG
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.data.repository.MeetingRepository

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val meetingRepository: MeetingRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val userId: Int = checkNotNull(savedStateHandle[USER_ID_ARG])

    private val _uiState = MutableStateFlow(StatisticsUiState(isLoading = true))
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    init {
        loadStatistics()
    }

    private fun loadStatistics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val meetings = meetingRepository.getMeetingHistory(userId)

                val typeStats = meetings
                    .groupBy { it.type }
                    .map { (type, list) -> TypeStatistic(type, list.size) }
                    .sortedByDescending { it.count }

                val subjectStats = meetings
                    .groupBy { it.subject } // Grupisemo po novom polju 'subject'
                    .map { (subject, list) -> SubjectStatistic(subject, list.size) }
                    .sortedByDescending { it.count }

                val monthlyStats = processMonthlyStatistics(meetings)

                _uiState.update {
                    it.copy(
                        typeStats = typeStats,
                        monthlyStats = monthlyStats,
                        subjectStats = subjectStats,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Greška pri učitavanju statistike: ${e.message}"
                    )
                }
            }
        }
    }

    private fun processMonthlyStatistics(meetings: List<com.example.bystudents4students.data.model.MeetingHistory>): List<MonthlyStatistic> {
        val dateFormat = SimpleDateFormat("dd. MMM yyyy.", Locale.getDefault())
        val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())

        val statsMap = mutableMapOf<Int, MonthlyStatistic>()
        val calendar = Calendar.getInstance()


        meetings.forEach { meeting ->
            try {
                val date = dateFormat.parse(meeting.date)
                calendar.time = date
                val month = calendar.get(Calendar.MONTH) // 0-11
                val monthName = monthFormat.format(date).capitalize(Locale.getDefault())

                val currentStat = statsMap.getOrDefault(month, MonthlyStatistic(monthName, 0, 0))

                if (meeting.type.contains("Grupni", ignoreCase = true)) {
                    statsMap[month] = currentStat.copy(groupCount = currentStat.groupCount + 1)
                } else {
                    statsMap[month] = currentStat.copy(individualCount = currentStat.individualCount + 1)
                }
            } catch (e: Exception) {
            }
        }

        return statsMap.entries
            .sortedBy { it.key }
            .map { it.value }
    }
}