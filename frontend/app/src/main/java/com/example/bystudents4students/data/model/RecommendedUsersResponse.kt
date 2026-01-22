package com.example.bystudents4students.data.model

data class RecommendedUsersResponse(
    val users: List<RecommendedUser>,
    val availableSlots: Int
)