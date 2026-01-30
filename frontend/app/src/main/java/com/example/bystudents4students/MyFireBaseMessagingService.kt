package com.example.bystudents4students

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.data.model.Chat.ChatState
import com.example.bystudents4students.data.repository.NotificationRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MyFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var notificationRepository: NotificationRepository

    @Inject
    lateinit var tokenManager: TokenManager

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM_TEST", "Dobijen novi token: $token")
        sendTokenToServer(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d("FCM_TEST", "Poruka od: ${remoteMessage.from}")

        val title = remoteMessage.notification?.title ?: remoteMessage.data["title"]
        val body = remoteMessage.notification?.body ?: remoteMessage.data["message"]

        val meetingId = remoteMessage.data["meetingId"]
        val senderId = remoteMessage.data["senderId"]
        val type = remoteMessage.data["type"]

        val serverNotificationId = remoteMessage.data["notificationId"]

        if (type == "CHAT" && meetingId != null && meetingId == ChatState.activeChatId.toString()) {
            Log.d("FCM_TEST", "Korisnik je već u ovom četu, preskačem notifikaciju.")
            return
        }

        showNotification(title, body, meetingId, type,serverNotificationId)
    }

    private fun showNotification(title: String?, message: String?, meetingId: String?, type: String?,notificationId: String?) {
        val channelId = "notifikacije_id"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val intent = Intent(this, MainActivity::class.java).apply {
            action = "OPEN_MEETING_DETAILS"
            putExtra("meetingId", meetingId)
            putExtra("type", type)
            putExtra("notificationId", notificationId)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            meetingId?.hashCode() ?: 0, // Unikatan ID za ovaj sastanak
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Obaveštenja o sastancima",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Kanal za pozive na sastanke i druženje"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.mipmap.ic_launcher) // Možeš staviti bilo koju ikonicu ovde
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationId = meetingId?.toIntOrNull() ?: System.currentTimeMillis().toInt()
        notificationManager.notify(notificationId, notification)
    }

    private fun sendTokenToServer(token: String) {
        scope.launch {
            val userId = tokenManager.getUserId()
            if (userId != -1) {
                notificationRepository.updateFcmToken(userId, token)
                Log.d("FCM_SYNC", "Token uspešno osvežen za korisnika $userId")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
    }
}