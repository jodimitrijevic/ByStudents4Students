package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.Chat.*
import com.microsoft.signalr.HubConnectionState
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface ChatRepository {

    val messageFlow: SharedFlow<ChatMessage>
    val errorFlow: SharedFlow<String>
    val connectionStateFlow: SharedFlow<HubConnectionState>
    val userLeftFlow: SharedFlow<Pair<Int, Int>>

    fun connect()
    fun disconnect()
    fun isConnected(): Boolean

    fun sendMessage(meetingId: Int, text: String)
    fun joinMeeting(meetingId: Int)
    fun leaveMeeting(meetingId: Int)

    suspend fun getMyChats(): Result<List<ChatListItem>>
    suspend fun getChatDetails(meetingId: Int): Result<ChatDetails>
    suspend fun getMessages(meetingId: Int, page: Int = 1, pageSize: Int = 50): Result<List<ChatMessage>>
    suspend fun leaveChat(meetingId: Int): Result<Unit>
}