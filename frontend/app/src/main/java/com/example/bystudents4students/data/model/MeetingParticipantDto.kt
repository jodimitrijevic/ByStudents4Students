package com.example.bystudents4students.data.model

import com.google.gson.annotations.SerializedName

data class MeetingParticipantDto(
    val userId: Int,
    val firstName: String,
    val lastName: String,
    val university: String?,
    val faculty: String?,
    @SerializedName("profileImage")
    val profileImageUrl: String?,
    val status: String?
)
