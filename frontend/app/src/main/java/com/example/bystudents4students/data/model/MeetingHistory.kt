package com.example.bystudents4students.data.model

data class MeetingHistory(
    val id: Int,
    val title: String,
    val subject: String?,
    val type: String,
    val date: String,
    val activityTypeId: Int,
    val activityTypeName: String?,
    val groupType: String  // ✅ Dodaj
)