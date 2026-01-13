package com.example.bystudents4students.data.model.Chat

import java.util.Date

data class ChatMessage(
    val id: Int,
    val meetingId: Int,
    val userId: Int,
    val senderName: String,
    val senderImage: String,
    val text: String,
    val timestamp: Date
)
data class ChatListItem(
    val meetingId: Int,
    val meetingTitle: String,
    val groupType: String,
    val chatImage: String?,
    val lastMessage: String,
    val lastMessageTime: Date?,
    val unreadCount: Int,
    val participantCount: Int
)

data class ChatDetails(
    val meetingId: Int,
    val meetingTitle: String,
    val groupType: String,
    val participants: List<ChatParticipant>,
    val messages: List<ChatMessage>
)

data class ChatParticipant(
    val userId: Int,
    val firstName: String,
    val lastName: String,
    val profileImage: String?,
    val isCreator: Boolean
)

data class SendMessageRequest(
    val meetingID: Int,
    val text: String
)

data class LeaveChatRequest(
    val meetingID: Int
)