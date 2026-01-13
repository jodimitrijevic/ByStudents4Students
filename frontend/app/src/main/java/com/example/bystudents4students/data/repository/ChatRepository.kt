package com.example.bystudents4students.data.repository
import com.example.bystudents4students.data.api.ChatApi
import com.example.bystudents4students.data.model.Chat.*
import com.example.bystudents4students.data.signalR.SignalRChatManager
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject
import javax.inject.Singleton
@Singleton
class ChatRepository @Inject constructor(
    private val chatApi: ChatApi,
    private val signalRChatManager: SignalRChatManager
) {
    // SignalR flows
    val messageFlow: SharedFlow<ChatMessage> = signalRChatManager.messageFlow
    val errorFlow: SharedFlow<String> = signalRChatManager.errorFlow
    val connectionStateFlow = signalRChatManager.connectionStateFlow
    val userLeftFlow = signalRChatManager.userLeftFlow

    // Connection management
    fun connect() = signalRChatManager.connect()
    fun disconnect() = signalRChatManager.disconnect()
    fun isConnected() = signalRChatManager.isConnected()

    // SignalR operations
    fun sendMessage(meetingId: Int, text: String) {
        signalRChatManager.sendMessage(meetingId, text)
    }

    fun joinMeeting(meetingId: Int) {
        signalRChatManager.joinMeeting(meetingId)
    }

    fun leaveMeeting(meetingId: Int) {
        signalRChatManager.leaveMeeting(meetingId)
    }

    // REST API operations
    suspend fun getMyChats(): Result<List<ChatListItem>> {
        return try {
            val response = chatApi.getMyChats()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch chats: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getChatDetails(meetingId: Int): Result<ChatDetails> {
        return try {
            val response = chatApi.getChatDetails(meetingId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch chat details: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMessages(meetingId: Int, page: Int = 1, pageSize: Int = 50): Result<List<ChatMessage>> {
        return try {
            val response = chatApi.getMessages(meetingId, page, pageSize)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch messages: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun leaveChat(meetingId: Int): Result<Unit> {
        return try {
            val response = chatApi.leaveChat(LeaveChatRequest(meetingId))
            if (response.isSuccessful) {
                leaveMeeting(meetingId) // Also leave via SignalR
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to leave chat: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}