package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.Rating.RatingCreateRequest
import com.example.bystudents4students.data.model.appNotification.AppNotificationView
import com.example.bystudents4students.data.model.appNotification.FcmTokenRequest
import com.example.bystudents4students.data.model.appNotification.MeetingInvitationDto
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface NotificationApi {
    @GET("Notification/by-user")
    suspend fun getMyNotifications(): Response<List<AppNotificationView>>

    @POST("Notification/token")
    suspend fun updateFcmToken(
        @Body request: FcmTokenRequest
    ): Response<Unit>

    @POST("Notification/invite")
    suspend fun inviteToMeeting(
        @Body invitation: MeetingInvitationDto
    ): Response<ResponseBody>

    @DELETE("Notification/{id}")
    suspend fun deleteNotification(
        @Path("id") id: Int
    ): Response<ResponseBody>

    @DELETE("Notification/request/{meetingId}/{receiverId}")
    suspend fun deleteRequestNotification(
        @Path("meetingId") meetingId: Int,
        @Path("receiverId") receiverId: Int
    ): Response<Unit>
}