package com.example.bystudents4students.ui.meeting_filter

data class MeetingFilterUiState(
    val type: String? = null,
    val subject: String? = null,
    val location: String? = null,
    val dateFrom: String? = null, 
    val dateTo: String? = null,
    val minParticipants: Int? = null,
    val maxParticipants: Int? = null
)
