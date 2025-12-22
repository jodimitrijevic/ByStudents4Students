package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MeetingCreateRequest
import com.example.bystudents4students.data.model.MeetingHistory
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface MeetingApi {
    @POST("meeting")
    suspend fun createMeeting(
        @Body meetingCreateRequest: MeetingCreateRequest
    ): Response<MeetingCreateRequest>

    @DELETE("Meeting/{id}")
    suspend fun deleteMeeting(@Path("id") id: Int)

    @GET("Interest")
    suspend fun getAllInterests(): List<Interest>

    @GET("Meeting/history/{userId}")
    suspend fun getMeetingHistory(@Path("userId") userId: Int): List<MeetingHistory>
    @GET("Meeting/active/{userId}")
    suspend fun getActiveMeetings(@Path("userId") userId: Int): List<MeetingHistoryDetails>
    @GET("Meeting/{id}")
    suspend fun getMeetingDetails(@Path("id") meetingId: Int): MeetingHistoryDetails
}