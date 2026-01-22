package com.example.bystudents4students.data.repository
import com.example.bystudents4students.data.api.ChatApi
import com.example.bystudents4students.data.model.Chat.*
import com.example.bystudents4students.data.signalR.SignalRChatManager
import com.example.bystudents4students.di.RegularRetrofit
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject
import javax.inject.Singleton
@Singleton
class ChatRepositoryImpl @Inject constructor(
    @RegularRetrofit private val chatApi: ChatApi,
    private val signalRChatManager: SignalRChatManager
) : ChatRepository {
    // SignalR flows
    override val messageFlow: SharedFlow<ChatMessage> = signalRChatManager.messageFlow
    override val errorFlow: SharedFlow<String> = signalRChatManager.errorFlow
    override val connectionStateFlow = signalRChatManager.connectionStateFlow
    override val userLeftFlow = signalRChatManager.userLeftFlow
    override val messageReadFlow: SharedFlow<Pair<Int, Int>> = signalRChatManager.messageReadFlow
    override val joinMeetingGroupFlow: SharedFlow<Int> = signalRChatManager.joinMeetingGroupFlow
    override val updateChatListFlow: SharedFlow<Unit> = signalRChatManager.updateChatListFlow

    // Connection management
    override fun connect() = signalRChatManager.connect()
    override suspend fun disconnect() = signalRChatManager.disconnect()
    override fun isConnected() = signalRChatManager.isConnected()

    // SignalR operations
    override fun sendMessage(meetingId: Int, text: String) {
        signalRChatManager.sendMessage(meetingId, text)
    }

    override fun joinMeeting(meetingId: Int) {
        signalRChatManager.joinMeeting(meetingId)
    }

    override fun leaveMeeting(meetingId: Int) {
        signalRChatManager.leaveMeeting(meetingId)
    }

    override fun leaveMeetingPresence(meetingId: Int) {
        signalRChatManager.leaveMeetingPresence(meetingId)
    }

    override fun markAsRead(meetingId: Int, lastReadMessageId: Int) {
        signalRChatManager.markAsRead(meetingId, lastReadMessageId)
    }

    // REST API operations
    override suspend fun getMyChats(): Result<List<ChatListItem>> {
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

    override suspend fun getChatDetails(meetingId: Int): Result<ChatDetails> {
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

    override suspend fun getMessages(meetingId: Int, page: Int , pageSize: Int ): Result<PaginatedMessagesResponse> {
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

    override suspend fun leaveChat(meetingId: Int): Result<Unit> {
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