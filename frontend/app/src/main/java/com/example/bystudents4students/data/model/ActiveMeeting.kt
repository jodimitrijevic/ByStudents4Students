package com.example.bystudents4students.data.model

data class ActiveMeeting(
    val id: Int,
    val title: String,
    val activityTypeId: Int,
    val activityTypeName: String?,
    val type: String,
    val subjectId: Int?,
    val subjectName: String?,
    val gender: String,
    val location: String,
    val date: String,
    val timeFrom: String,
    val timeTo: String,
    val groupType: String,
    val participantCount: Int,
    val userId: Int, // Admin userId
    val admin: UserProfile?,
    val participants: List<MeetingParticipantDto> = emptyList(),
    val isPrivate: Boolean
)