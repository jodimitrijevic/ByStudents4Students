package com.example.bystudents4students.data.model.Chat

import java.util.Date

data class ChatMessage(
    val id: Int,
    val meetingID: Int,
    val userID: Int,
    val senderName: String,
    val senderImage: String,
    val text: String,
    val timestamp: String
)
data class ChatListItem(
    val meetingID: Int,
    val meetingTitle: String,
    val groupType: String,
    val chatImage: String?,
    val lastMessage: String,
    val lastMessageTime: String?,
    val unreadCount: Int,
    val participantCount: Int,
    val lastReadMessageID: Int?,
    val isMeetingEnded: Boolean
)

data class ChatDetails(
    val meetingID: Int,
    val meetingTitle: String,
    val groupType: String,
    val participants: List<ChatParticipant>,
    val messages: List<ChatMessage>,
    val isMeetingEnded: Boolean
)

data class ChatParticipant(
    val userID: Int,
    val firstName: String,
    val lastName: String,
    val profileImage: String?,
    val isCreator: Boolean
)

data class PaginatedMessagesResponse(
    val messages: List<ChatMessage>,
    val totalMessages: Int,
    val currentPage: Int,
    val pageSize: Int,
    val hasMoreMessages: Boolean
)

data class SendMessageRequest(
    val meetingID: Int,
    val text: String
)

data class LeaveChatRequest(
    val meetingID: Int
)
object ChatState {
    var activeChatId: Int? = null
}