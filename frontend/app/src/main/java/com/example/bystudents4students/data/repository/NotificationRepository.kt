package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.appNotification.AppNotificationView
import com.example.bystudents4students.data.model.appNotification.MeetingInvitationDto

interface NotificationRepository {
    suspend fun getMyNotifications(): Result<List<AppNotificationView>>

    suspend fun updateFcmToken(userId: Int, token: String): Result<Unit>

    suspend fun inviteToMeeting(invitation: MeetingInvitationDto): Result<Boolean>

    suspend fun deleteNotification(id: Int): Result<Boolean>
    suspend fun deleteRequestNotification(meetingId: Int, receiverId: Int): Result<Unit>
}