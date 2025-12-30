package com.example.bystudents4students.data.model

data class MeetingParticipantDto(
    val userId: Int,
    val firstName: String,
    val lastName: String,
    val university: String?,
    val faculty: String?,
    val profileImageUrl: String?
)
