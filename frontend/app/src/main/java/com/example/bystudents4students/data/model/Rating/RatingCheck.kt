package com.example.bystudents4students.data.model.Rating

data class RatingCheck(
    val meetingId: Int,
    val ratedUserId: Int,
    val raterUserId: Int,
    val hasRated: Boolean,
    val existingRating: RatingCreateRequest?
)