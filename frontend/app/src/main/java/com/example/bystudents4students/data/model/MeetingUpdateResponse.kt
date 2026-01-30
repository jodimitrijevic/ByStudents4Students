package com.example.bystudents4students.data.model

data class MeetingUpdateResponse(
    val id: Int,
    val title: String,
    val activityTypeId: Int,
    val subjectId: Int?,
    val gender: String,
    val timeFrom: String,
    val timeTo: String,
    val date: String,
    val isOnline: Boolean,
    val location: String,
    val groupType: String,
    val participantCount: Int,
    val type: String,
    val userId: Int
)
