package com.example.bystudents4students.ui.meeting_statistics

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.ui.blocked_users.USER_ID_ARG
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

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

                val totalMeetings = meetings.size

                val typeStats = meetings
                    .groupBy { it.type }
                    .map { (type, list) -> TypeStatistic(type, list.size) }
                    .sortedByDescending { it.count }

                val activityTypeStats = meetings
                    .groupBy { it.activityTypeName ?: "Nepoznato" }
                    .map { (name, list) ->
                        ActivityTypeStatistic(
                            activityTypeName = name,
                            count = list.size
                        )
                    }
                    .sortedByDescending { it.count }

                val genderStatsMap = mutableMapOf<String, Int>()
                meetings.forEach { meeting ->
                    try {
                        val detailsResult = meetingRepository.getMeetingDetails2(meeting.id)
                        val gender = detailsResult.gender
                        genderStatsMap[gender] = genderStatsMap.getOrDefault(gender, 0) + 1
                    } catch (e: Exception) {
                        // Skip meetings that fail to load
                    }
                }

                val genderStats = genderStatsMap
                    .map { (gender, count) -> GenderStatistic(gender, count) }
                    .sortedByDescending { it.count }

                val participantFrequencyMap = mutableMapOf<Int, MutableMap<String, Any>>()
                meetings.forEach { meeting ->
                    try {
                        val participantsResult = meetingRepository.getMeetingParticipants(meeting.id)
                        if (participantsResult.isSuccess) {
                            val participants = participantsResult.getOrNull() ?: emptyList()
                            participants.forEach { participant ->
                                if (participant.userId != userId) {
                                    val existingData = participantFrequencyMap.getOrPut(participant.userId) {
                                        mutableMapOf(
                                            "name" to "${participant.firstName} ${participant.lastName}",
                                            "imageUrl" to (participant.profileImageUrl ?: ""),
                                            "count" to 0
                                        )
                                    }
                                    existingData["count"] = (existingData["count"] as Int) + 1
                                }
                            }
                        }
                    } catch (e: Exception) {
                        // Skip meetings that fail to load participants
                    }
                }

                val topParticipants = participantFrequencyMap
                    .map { (_, data) ->
                        ParticipantFrequency(
                            participantName = data["name"] as String,
                            participantImageUrl = data["imageUrl"] as? String,
                            meetingCount = data["count"] as Int
                        )
                    }
                    .sortedByDescending { it.meetingCount }
                    .take(5)

                _uiState.update {
                    it.copy(
                        activityTypeStats = activityTypeStats,
                        typeStats = typeStats,
                        genderStats = genderStats,
                        topParticipants = topParticipants,
                        totalMeetings = totalMeetings,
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

    private fun getActivityTypeName(activityTypeId: Int): String {
        return when (activityTypeId) {
            1 -> "Kafa"
            2 -> "Učenje"
            3 -> "Druženje"
            else -> "Nepoznato"
        }
    }
}