package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.RatingApi
import com.example.bystudents4students.data.model.Rating.RatingCheck
import com.example.bystudents4students.data.model.Rating.RatingCreateRequest
import com.example.bystudents4students.data.model.Rating.UserRatingSummary
import com.example.bystudents4students.di.RegularRetrofit
import javax.inject.Inject

interface RatingRepository {
    suspend fun submitRating(rating: RatingCreateRequest): Result<Unit>
    suspend fun checkIfRated(meetingId: Int, ratedUserId: Int, raterUserId: Int): RatingCheck
    suspend fun getUserRatingSummary(userId: Int): UserRatingSummary
}