package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.Rating.RatingCheck
import com.example.bystudents4students.data.model.Rating.RatingCreateRequest
import com.example.bystudents4students.data.model.Rating.UserRatingSummary
import retrofit2.Response
import retrofit2.http.*

interface RatingApi {

    @POST("Rating")
    suspend fun submitRating(@Body rating: RatingCreateRequest): Response<Unit>

    @GET("Rating/check")
    suspend fun checkIfRated(
        @Query("meetingId") meetingId: Int,
        @Query("ratedUserId") ratedUserId: Int,
        @Query("raterUserId") raterUserId: Int
    ): RatingCheck

    @GET("Rating/user/{userId}/summary")
    suspend fun getUserRatingSummary(@Path("userId") userId: Int): UserRatingSummary
}