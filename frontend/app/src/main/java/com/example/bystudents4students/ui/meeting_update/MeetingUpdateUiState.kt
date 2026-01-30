package com.example.bystudents4students.ui.meeting_update

import com.example.bystudents4students.data.model.MeetingParticipantDto
import com.example.bystudents4students.data.model.RecommendedUser

data class MeetingUpdateUiState(
    val id: Int = 0,
    val title: String = "",
    val gender: String = "",
    val timeFrom: String = "",
    val timeTo: String = "",
    val date: String = "",
    val location: String? = null,
    val isOnline: Boolean = false,
    val groupType: String = "",
    val participantCount: Int = 0,
    val type: String = "",

    val activityTypeName: String = "",
    val subjectName: String = "",

    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,

    val participants: List<MeetingParticipantDto> = emptyList(),
    val isParticipantsLoading: Boolean = false,
    val participantError: String? = null,

    val requests: List<MeetingParticipantDto> = emptyList(),
    val isRequestsLoading: Boolean = false,
    val requestError: String? = null,

    val errors: Map<String, String> = emptyMap(),
    val adminUserId: Int? = null,

    val invitationSuggestions: List<RecommendedUser> = emptyList(),
    val isInvitationsLoading: Boolean = false,
    val invitationError: String? = null,

    val activityTypeId: Int = 0,
    val interestId: Int? = null
)
