package com.example.bystudents4students.ui.meeting_details

import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.data.model.MeetingParticipantDto
import com.example.bystudents4students.data.model.MeetingViewDto
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.ui.meeting_update.ParticipantActionType

data class DetailsUiState(
    val meetingDetails: MeetingHistoryDetails? = null,
    val meeting: MeetingViewDto? = null,
    val admin: UserProfile? = null,
    val participants: List<MeetingParticipantDto> = emptyList(),
    val blockedUserIds: Set<Int> = emptySet(),
    val interestName: String? = null,
    val subjectName: String? = null,
    val canEdit: Boolean = false,
    val isMember: Boolean = false,
    val isFinished: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
    val leaveError: String? = null,
    val usersWhoBlockedMeIds: Set<Int> = emptySet(),
)