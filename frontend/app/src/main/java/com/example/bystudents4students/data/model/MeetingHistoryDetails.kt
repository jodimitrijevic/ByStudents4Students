package com.example.bystudents4students.data.model

data class MeetingHistoryDetails(
    val id: Int,
    val title: String,
    val type: String,
    val subject: String?,
    val location: String,
    val gender: String,
    val date: String,
    val timeFrom: String,
    val timeTo: String,
    val groupType: String,
    val activityTypeId: Int,
    val activityTypeName: String?
)