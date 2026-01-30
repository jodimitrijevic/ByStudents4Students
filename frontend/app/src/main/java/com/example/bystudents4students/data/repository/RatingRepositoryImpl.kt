package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.RatingApi
import com.example.bystudents4students.data.model.Rating.RatingCheck
import com.example.bystudents4students.data.model.Rating.RatingCreateRequest
import com.example.bystudents4students.data.model.Rating.UserRatingSummary
import com.example.bystudents4students.di.RegularRetrofit
import javax.inject.Inject

class RatingRepositoryImpl @Inject constructor(
    @RegularRetrofit private val apiService: RatingApi
) : RatingRepository {

    override suspend fun submitRating(rating: RatingCreateRequest): Result<Unit> {
        return try {
            val response = apiService.submitRating(rating)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun checkIfRated(
        meetingId: Int,
        ratedUserId: Int,
        raterUserId: Int
    ): RatingCheck {
        return apiService.checkIfRated(meetingId, ratedUserId, raterUserId)
    }

    override suspend fun getUserRatingSummary(userId: Int): UserRatingSummary {
        return apiService.getUserRatingSummary(userId)
    }
}