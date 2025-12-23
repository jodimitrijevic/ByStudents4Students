package com.example.bystudents4students.data.model.Rating

data class RatingCreateRequest(
    val ratedUserId: Int,
    val raterUserId: Int,
    val meetingId: Int,
    val communicationQuality: Int,  // 1-5
    val accuracyAndReliability: Int, // 1-5
    val teamWork: Int                // 1-5
)