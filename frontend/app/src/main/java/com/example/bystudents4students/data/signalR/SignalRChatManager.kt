package com.example.bystudents4students.data.signalR

import com.example.bystudents4students.data.helpers.TokenManager
import android.util.Log
import com.example.bystudents4students.data.model.Chat.*
import com.google.gson.Gson
import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder
import com.microsoft.signalr.HubConnectionState
import io.reactivex.rxjava3.core.Single
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
@Singleton
class SignalRChatManager @Inject constructor(
    private val tokenManager: TokenManager
) {
    companion object {
        private const val TAG = "SignalRChatManager"
        private const val HUB_URL = "http://10.0.2.2:5000/chatHub"
    }

    private var hubConnection: HubConnection? = null
    private val gson = Gson()
    private val scope = CoroutineScope(Dispatchers.IO)


    private val _messageFlow = MutableSharedFlow<ChatMessage>(replay = 0)
    val messageFlow: SharedFlow<ChatMessage> = _messageFlow.asSharedFlow()


    private val _errorFlow = MutableSharedFlow<String>(replay = 0)
    val errorFlow: SharedFlow<String> = _errorFlow.asSharedFlow()


    private val _connectionStateFlow = MutableSharedFlow<HubConnectionState>(replay = 1)
    val connectionStateFlow: SharedFlow<HubConnectionState> = _connectionStateFlow.asSharedFlow()


    private val _userLeftFlow = MutableSharedFlow<Pair<Int, Int>>(replay = 0) // userId, meetingId
    val userLeftFlow: SharedFlow<Pair<Int, Int>> = _userLeftFlow.asSharedFlow()

    init {
        setupHubConnection()
    }

    private fun setupHubConnection() {
        val token = tokenManager.getAccessToken()

        if (token.isNullOrEmpty()) {
            Log.e(TAG, "No access token available")
            return
        }

        hubConnection = HubConnectionBuilder.create(HUB_URL)
            .withAccessTokenProvider(Single.defer { Single.just(token) })
            .build()

        // Listener za primanje poruka
        hubConnection?.on("ReceiveMessage", { message: Any ->
            scope.launch {
                try {
                    val json = gson.toJson(message)
                    val chatMessage = gson.fromJson(json, ChatMessage::class.java)
                    _messageFlow.emit(chatMessage)
                    Log.d(TAG, "Message received: ${chatMessage.text}")
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing message", e)
                }
            }
        }, Any::class.java)

        // Listener za greške
        hubConnection?.on("Error", { error: String ->
            scope.launch {
                _errorFlow.emit(error)
                Log.e(TAG, "SignalR Error: $error")
            }
        }, String::class.java)

        // Listener za user left
        hubConnection?.on("UserLeft", { data: Any ->
            scope.launch {
                try {
                    val json = gson.toJson(data)
                    val map = gson.fromJson(json, Map::class.java) as Map<String, Any>
                    val userId = (map["userId"] as Double).toInt()
                    val meetingId = (map["meetingId"] as Double).toInt()
                    _userLeftFlow.emit(Pair(userId, meetingId))
                    Log.d(TAG, "User $userId left meeting $meetingId")
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing UserLeft event", e)
                }
            }
        }, Any::class.java)

        // Connection closed callback
        hubConnection?.onClosed { error ->
            scope.launch {
                _connectionStateFlow.emit(HubConnectionState.DISCONNECTED)
                error?.let {
                    Log.e(TAG, "Connection closed with error: ${it.message}")
                } ?: Log.d(TAG, "Connection closed")
            }
        }
    }

    fun connect() {
        scope.launch {
            try {
                if (hubConnection?.connectionState != HubConnectionState.CONNECTED) {
                    hubConnection?.start()?.blockingAwait()
                    _connectionStateFlow.emit(HubConnectionState.CONNECTED)
                    Log.d(TAG, "Connected to SignalR hub")
                }
            } catch (e: Exception) {
                _connectionStateFlow.emit(HubConnectionState.DISCONNECTED)
                Log.e(TAG, "Failed to connect to SignalR hub", e)
                _errorFlow.emit("Failed to connect: ${e.message}")
            }
        }
    }

    fun disconnect() {
        scope.launch {
            try {
                hubConnection?.stop()?.blockingAwait()
                _connectionStateFlow.emit(HubConnectionState.DISCONNECTED)
                Log.d(TAG, "Disconnected from SignalR hub")
            } catch (e: Exception) {
                Log.e(TAG, "Error disconnecting from SignalR hub", e)
            }
        }
    }

    fun sendMessage(meetingId: Int, text: String) {
        scope.launch {
            try {
                if (hubConnection?.connectionState == HubConnectionState.CONNECTED) {
                    val message = SendMessageRequest(meetingId, text)
                    hubConnection?.invoke("SendMessage", message)?.blockingAwait()
                    Log.d(TAG, "Message sent to meeting $meetingId")
                } else {
                    Log.e(TAG, "Cannot send message: Not connected")
                    _errorFlow.emit("Not connected to chat server")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error sending message", e)
                _errorFlow.emit("Failed to send message: ${e.message}")
            }
        }
    }

    fun joinMeeting(meetingId: Int) {
        scope.launch {
            try {
                if (hubConnection?.connectionState == HubConnectionState.CONNECTED) {
                    hubConnection?.invoke("JoinMeeting", meetingId)?.blockingAwait()
                    Log.d(TAG, "Joined meeting $meetingId")
                } else {
                    Log.e(TAG, "Cannot join meeting: Not connected")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error joining meeting", e)
            }
        }
    }

    fun leaveMeeting(meetingId: Int) {
        scope.launch {
            try {
                if (hubConnection?.connectionState == HubConnectionState.CONNECTED) {
                    hubConnection?.invoke("LeaveMeeting", meetingId)?.blockingAwait()
                    Log.d(TAG, "Left meeting $meetingId")
                } else {
                    Log.e(TAG, "Cannot leave meeting: Not connected")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error leaving meeting", e)
            }
        }
    }

    fun isConnected(): Boolean {
        return hubConnection?.connectionState == HubConnectionState.CONNECTED
    }
}