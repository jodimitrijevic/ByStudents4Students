package com.example.bystudents4students.data.model

data class InviteRequest(
    val meetingId: Int,
    val userIds: List<Int>
)