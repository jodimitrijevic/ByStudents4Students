package com.example.bystudents4students.data.model

data class RecommendedMeetingDto(
    val id: Int,
    val title: String,
    val activityTypeId: Int? = null,
    val subjectId: Int? = null,
    val gender: String? = null,
    val location: String? = null,
    val isOnline: Boolean? = null,
    val groupType: String? = null,
    val date: String? = null,
    val timeFrom: String? = null,
    val timeTo: String? = null
)