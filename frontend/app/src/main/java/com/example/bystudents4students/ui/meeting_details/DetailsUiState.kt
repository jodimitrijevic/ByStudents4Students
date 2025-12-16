package com.example.bystudents4students.ui.meeting_details

import com.example.bystudents4students.data.model.MeetingHistoryDetails

data class DetailsUiState(
    val meetingDetails: MeetingHistoryDetails? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)