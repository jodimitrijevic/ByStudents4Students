package com.example.bystudents4students.ui.meeting_statistics

data class ActivityTypeStatistic(
    val activityTypeName: String,
    val count: Int
)

data class TypeStatistic(
    val typeName: String,
    val count: Int
)

data class GenderStatistic(
    val gender: String,
    val count: Int
)

data class ParticipantFrequency(
    val participantName: String,
    val participantImageUrl: String?,
    val meetingCount: Int
)

data class StatisticsUiState(
    val activityTypeStats: List<ActivityTypeStatistic> = emptyList(),
    val typeStats: List<TypeStatistic> = emptyList(),
    val genderStats: List<GenderStatistic> = emptyList(),
    val topParticipants: List<ParticipantFrequency> = emptyList(),
    val totalMeetings: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)