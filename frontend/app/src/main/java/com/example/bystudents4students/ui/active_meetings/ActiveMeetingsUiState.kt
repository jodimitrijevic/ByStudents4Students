package com.example.bystudents4students.ui.active_meetings

import com.example.bystudents4students.data.model.ActiveMeeting

data class ActiveMeetingsUiState(
    val allMeetings: List<ActiveMeeting> = emptyList(),
    val selectedType: MeetingType = MeetingType.PRIVATE,
    val isLoading: Boolean = false,
    val error: String? = null
)

enum class MeetingType {
    PRIVATE, PUBLIC
}