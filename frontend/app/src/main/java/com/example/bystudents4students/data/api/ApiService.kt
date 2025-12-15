package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.BlockedUser
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MeetingHistory
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.UserCreateRequest
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Path

interface ApiService {
    @GET("StudyProgram/faculty/{facultyId}")
    suspend fun getStudyProgramsByFaculty(@Path("facultyId") facultyId: Int): List<StudyProgram>

    @GET("Interest")
    suspend fun getAllInterests(): List<Interest>

    @PUT("User/{id}")
    suspend fun updateUserProfile(@Path("id") userId: Int, @Body profile: UserCreateRequest)
    @GET("User/{id}")
    suspend fun getUserProfile(@Path("id") userId: Int): UserProfile

    @GET("BlockedUser/list/{userId}")
    suspend fun getBlockedUsers(@Path("userId") userId: Int): List<BlockedUser>

    @DELETE("BlockedUser/unblock/{blockerId}/{blockedId}")
    suspend fun unblockUser(
        @Path("blockerId") blockerId: Int,
        @Path("blockedId") blockedId: Int
    ): Response<Unit>

    @GET("Meeting/history/{userId}")
    suspend fun getMeetingHistory(@Path("userId") userId: Int): List<MeetingHistory>
    @GET("Meeting/active/{userId}")
    suspend fun getActiveMeetings(@Path("userId") userId: Int): List<MeetingHistoryDetails>
    @GET("Meeting/{id}")
    suspend fun getMeetingDetails(@Path("id") meetingId: Int): MeetingHistoryDetails
}