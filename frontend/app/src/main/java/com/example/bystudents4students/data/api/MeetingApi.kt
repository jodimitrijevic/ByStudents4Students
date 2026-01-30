package com.example.bystudents4students.data.api


import com.example.bystudents4students.data.model.InviteRequest
import com.example.bystudents4students.data.model.MeetingCreateRequest
import com.example.bystudents4students.data.model.MeetingParticipantDto
import com.example.bystudents4students.data.model.MeetingUpdateDto
import com.example.bystudents4students.data.model.MeetingUpdateResponse
import com.example.bystudents4students.data.model.MeetingHistory
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.data.model.MeetingViewDto
import com.example.bystudents4students.data.model.RecommendedMeetingDto
import com.example.bystudents4students.data.model.RecommendedMeetingFilter
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MeetingApi {
    @POST("meeting")
    suspend fun createMeeting(
        @Body meetingCreateRequest: MeetingCreateRequest
    ): Response<Int>

    @DELETE("Meeting/{id}")
    suspend fun deleteMeeting(@Path("id") id: Int)

    @GET("Meeting/update/{id}")
    suspend fun getMeetingById(
        @Path("id") id: Int
    ): MeetingUpdateResponse

    @PUT("Meeting/{id}")
    suspend fun updateMeeting(
        @Path("id") id: Int,
        @Body dto: MeetingUpdateDto
    ): Response<Unit>

    @GET("Meeting/{meetingId}/participants")
    suspend fun getMeetingParticipants(
        @Path("meetingId") meetingId: Int
    ): List<MeetingParticipantDto>

    @DELETE("Meeting/{meetingId}/participants/{userId}")
    suspend fun removeParticipant(
        @Path("meetingId") meetingId: Int,
        @Path("userId") userId: Int
    ): Response<Unit>

    @GET("Meeting/history/{userId}")
    suspend fun getMeetingHistory(@Path("userId") userId: Int): List<MeetingHistory>
    @GET("Meeting/history-details/{id}")

    suspend fun getMeetingHistoryDetails(@Path("id") meetingId: Int): MeetingHistoryDetails
    @GET("Meeting/active/{userId}")
    suspend fun getActiveMeetings(@Path("userId") userId: Int): List<MeetingViewDto>
    @GET("Meeting/{id}")
    suspend fun getMeetingDetails(@Path("id") meetingId: Int): MeetingViewDto

    @GET("Meeting/{id}")
    suspend fun getMeetingDetails2(@Path("id") meetingId: Int): MeetingHistoryDetails

    @GET("Meeting/{meetingId}/requests")
    suspend fun getMeetingRequests(
        @Path("meetingId") meetingId: Int
    ): List<MeetingParticipantDto>

    @DELETE("Meeting/{meetingId}/requests/{userId}")
    suspend fun removeRequest(
        @Path("meetingId") meetingId: Int,
        @Path("userId") userId: Int
    ): Response<Unit>

    @GET("meeting/recommended/{userId}")
    suspend fun getRecommendedMeetings(@Path("userId") userId: Int): List<RecommendedMeetingDto>
    @POST("meeting/recommended/{userId}/filter")
    suspend fun getFilteredRecommendedMeetings(
        @Path("userId") userId: Int,
        @Body filters: RecommendedMeetingFilter
    ): List<RecommendedMeetingDto>

    @POST("Meeting/join-public/{meetingId}")
    suspend fun joinPublicMeeting(
        @Path("meetingId") meetingId: Int
    ): Response<Unit>

    @POST("Meeting/join-private/{meetingId}")
    suspend fun joinPrivateMeeting(
        @Path("meetingId") meetingId: Int
    ): Response<Unit>

    @GET("Meeting/is-user-member/{meetingId}")
    suspend fun isUserMember(
        @Path("meetingId") meetingId: Int
    ): Response<Boolean>
    @POST("meeting/invite")
    suspend fun inviteUsers(@Body request: InviteRequest): Response<Unit>
}