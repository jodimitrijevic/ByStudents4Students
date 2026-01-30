package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.Chat.*
import com.microsoft.signalr.HubConnectionState
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface ChatRepository {

    val messageReadFlow: SharedFlow<Pair<Int, Int>>
    val messageFlow: SharedFlow<ChatMessage>
    val errorFlow: SharedFlow<String>
    val connectionStateFlow: SharedFlow<HubConnectionState>
    val userLeftFlow: SharedFlow<Pair<Int, Int>>

    val joinMeetingGroupFlow: SharedFlow<Int>
    val updateChatListFlow: SharedFlow<Unit>

    fun connect()
    suspend fun disconnect()
    fun isConnected(): Boolean

    fun sendMessage(meetingId: Int, text: String)
    fun joinMeeting(meetingId: Int)
    fun leaveMeeting(meetingId: Int)
    fun leaveMeetingPresence(meetingId: Int)

    suspend fun getMyChats(): Result<List<ChatListItem>>
    suspend fun getChatDetails(meetingId: Int): Result<ChatDetails>
    suspend fun getMessages(meetingId: Int, page: Int = 1, pageSize: Int = 50): Result<PaginatedMessagesResponse>
    suspend fun leaveChat(meetingId: Int): Result<Unit>
    fun markAsRead(meetingId: Int, lastReadMessageId: Int)
}