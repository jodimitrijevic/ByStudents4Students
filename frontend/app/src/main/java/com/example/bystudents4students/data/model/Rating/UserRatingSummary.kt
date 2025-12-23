package com.example.bystudents4students.data.model.Rating

data class UserRatingSummary(
    val userId: Int,
    val communicationQuality: Float,
    val accuracyAndReliability: Float,
    val teamWork: Float,
    val totalRatings: Int,
    val overallAverage: Float
)