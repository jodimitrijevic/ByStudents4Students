package com.example.bystudents4students.data.model

data class MeetingViewDto(
    val id: Int,
    val title: String,
    val activityTypeId: Int,
    val type: String,
    val subjectId: Int?,
    val gender: String,
    val location: String,
    val date: String,
    val timeFrom: String,
    val timeTo: String,
    val groupType: String,
    val participantCount: Int,
    val userId: Int
)