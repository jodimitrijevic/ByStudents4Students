package com.example.bystudents4students.data.model

data class MeetingUpdateDto(
    val id: Int,
    val title: String,
    val gender: String,
    val timeFrom: String,
    val timeTo: String,
    val date: String,
    val location: String?,
    val isOnline: Boolean,
    val groupType: String,
    val participantCount: Int,
    val type: String,
)
