package com.example.bystudents4students.data.signalR

import android.annotation.SuppressLint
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
import kotlinx.coroutines.delay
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
//        private const val HUB_URL = "http://softeng.pmf.kg.ac.rs:10040/chatHub"
//private const val HUB_URL = "http://10.0.2.2:5049/chatHub"
        private const val HUB_URL = "http://192.168.1.24:5049/chatHub"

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
    private val _joinMeetingGroupFlow = MutableSharedFlow<Int>(replay = 0) // meetingId
    val joinMeetingGroupFlow: SharedFlow<Int> = _joinMeetingGroupFlow.asSharedFlow()
    init {
        Log.d(TAG, "SignalRChatManager initialized")
    }

    private val _messageReadFlow = MutableSharedFlow<Pair<Int, Int>>(replay = 0) // UserId, MessageId
    val messageReadFlow: SharedFlow<Pair<Int, Int>> = _messageReadFlow.asSharedFlow()

    private val _updateChatListFlow = MutableSharedFlow<Unit>(replay = 0)
    val updateChatListFlow = _updateChatListFlow.asSharedFlow()

    private fun buildHubConnection() {
        val token = tokenManager.getAccessToken()

        if (token.isNullOrEmpty()) {
            Log.e(TAG, "No access token available - cannot build hub")
            return
        }

        Log.d(TAG, "Building new HubConnection with fresh token")

        hubConnection = HubConnectionBuilder.create(HUB_URL)
            .withAccessTokenProvider(Single.defer {
                val freshToken = tokenManager.getAccessToken() ?: ""
                Log.d(TAG, "SignalR is fetching token from Manager: $freshToken")
                Single.just(freshToken)
            })
            .build()
        registerHubListeners()
    }

    private fun registerHubListeners(){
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

        // Listener za obaveštenje da je neko pročitao poruke
        hubConnection?.on("MessageRead", { data: Any ->
            scope.launch {
                try {
                    val json = gson.toJson(data)
                    Log.d("DEBUG_SIGNALR", "Stiglo sa servera: $json")
                    val map = gson.fromJson(json, Map::class.java) as Map<String, Any>
                    val userId = (map["userId"] as Double).toInt()
                    val messageId = (map["messageId"] as Double).toInt()

                    _messageReadFlow.emit(Pair(userId, messageId))
                    Log.d(TAG, "User $userId read messages up to $messageId")
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing MessageRead event", e)
                }
            }
        }, Any::class.java)

        hubConnection?.on("JoinMeetingGroup", { data: Any ->
            scope.launch {
                try {
                    val json = gson.toJson(data)
                    val map = gson.fromJson(json, Map::class.java) as Map<String, Any>
                    val meetingId = (map["meetingId"] as Double).toInt()

                    _joinMeetingGroupFlow.emit(meetingId)

                    joinMeeting(meetingId)

                    Log.d(TAG, "Auto-joining meeting group $meetingId")
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing JoinMeetingGroup event", e)
                }
            }
        }, Any::class.java)
        hubConnection?.on("UpdateChatList") {
            scope.launch {
                try {
//                    val json = gson.toJson(data)
//                    val chatMessage = gson.fromJson(json, ChatMessage::class.java)
//
//                    _messageFlow.emit(chatMessage)
                    _updateChatListFlow.emit(Unit)
                    Log.d(TAG, "UpdateChatList received: triggering loadChats")
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing UpdateChatList", e)
                }
            }
        }
        hubConnection?.onClosed { error ->
            scope.launch {
                _connectionStateFlow.emit(HubConnectionState.DISCONNECTED)
                if (error != null) {
                    Log.e(TAG, "Veza prekinuta neplanirano: ${error.message}. Pokušavam rekonekciju...")
                    delay(2000)
                    connect()
                } else {
                    Log.d(TAG, "Veza zatvorena regularno (User logout ili stop).")
                }
            }
        }
    }
    @SuppressLint("CheckResult")
    fun connect() {

        val token = tokenManager.getAccessToken()
        if (token.isNullOrEmpty()) {
            Log.d(TAG, "Korisnik nije ulogovan, preskačem SignalR povezivanje.")
            return
        }

        if (hubConnection == null) {
            buildHubConnection()
        }

        if (hubConnection?.connectionState == HubConnectionState.DISCONNECTED) {
            hubConnection?.start()?.subscribe({
                Log.d(TAG, "Uspesna konekcija!")
                scope.launch { _connectionStateFlow.emit(HubConnectionState.CONNECTED) }
            }, {
                Log.e(TAG, "Greska pri povezivanju", it)
            })
        }
    }

    suspend fun disconnect() {
        try {
            if (hubConnection != null) {
                hubConnection!!.stop().blockingAwait()
                _connectionStateFlow.emit(HubConnectionState.DISCONNECTED)

                hubConnection = null
                Log.d(TAG, "SignalR veza zatvorena i objekat uništen.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Greska pri diskonekciji", e)
        }
    }

    fun sendMessage(meetingId: Int, text: String) {
        scope.launch {
            try {
                if (text.isBlank()) {
                    _errorFlow.emit("Message cannot be empty")
                    return@launch
                }
                if (hubConnection?.connectionState != HubConnectionState.CONNECTED) {
                    Log.d(TAG, "Veza nije aktivna, pokušavam direktan start...")
                    try {
                        hubConnection?.start()?.blockingAwait()
                        Log.d(TAG, "Veza uspešno uspostavljena preko blockingAwait")
                    } catch (e: Exception) {
                        Log.e(TAG, "Neuspešan start pre slanja", e)
                    }
                }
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
                    connect()
                    if (hubConnection?.connectionState == HubConnectionState.CONNECTED) {
                        hubConnection?.invoke("JoinMeeting", meetingId)?.blockingAwait()
                        Log.d(TAG, "Joined meeting $meetingId after reconnection")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error joining meeting", e)
                _errorFlow.emit("Failed to join meeting: ${e.message}")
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

    fun leaveMeetingPresence(meetingId: Int) {
        scope.launch {
            try {
                if (hubConnection?.connectionState == HubConnectionState.CONNECTED) {
                    hubConnection?.invoke("LeaveMeetingPresence", meetingId)?.blockingAwait()
                    Log.d(TAG, "SignalR: Napušten ekran četa $meetingId (prisustvo ugašeno)")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error leaving meeting presence", e)
            }
        }
    }

    fun isConnected(): Boolean {
        return hubConnection?.connectionState == HubConnectionState.CONNECTED
    }

    fun markAsRead(meetingId: Int, lastReadMessageId: Int) {
        scope.launch {
            try {
                if (hubConnection?.connectionState == HubConnectionState.CONNECTED) {
                    hubConnection?.invoke("MarkAsRead", meetingId, lastReadMessageId)?.blockingAwait()
                    Log.d(TAG, "Sent MarkAsRead for meeting $meetingId, last message $lastReadMessageId")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error calling MarkAsRead", e)
            }
        }
    }

}