package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.NotificationApi
import com.example.bystudents4students.data.model.appNotification.AppNotificationView
import com.example.bystudents4students.data.model.appNotification.FcmTokenRequest
import com.example.bystudents4students.data.model.appNotification.MeetingInvitationDto
import com.example.bystudents4students.di.RegularRetrofit
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    @RegularRetrofit private val notificationApi: NotificationApi
) : NotificationRepository {
    override suspend fun getMyNotifications(): Result<List<AppNotificationView>> {
        return try {
            val response = notificationApi.getMyNotifications()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Greška: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateFcmToken(
        userId: Int,
        token: String
    ): Result<Unit> {
        return try {
            val request = FcmTokenRequest(userId, token)
            val response = notificationApi.updateFcmToken(request)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Token update failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun inviteToMeeting(invitation: MeetingInvitationDto): Result<Boolean> {
        return try {
            val response = notificationApi.inviteToMeeting(invitation)
            Result.success(response.isSuccessful)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteNotification(id: Int): Result<Boolean> {
        return try {
            val response = notificationApi.deleteNotification(id)
            Result.success(response.isSuccessful)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    override suspend fun deleteRequestNotification(meetingId: Int, receiverId: Int): Result<Unit> {
        return try {
            val response = notificationApi.deleteRequestNotification(meetingId, receiverId)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Greška pri brisanju notifikacije"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}