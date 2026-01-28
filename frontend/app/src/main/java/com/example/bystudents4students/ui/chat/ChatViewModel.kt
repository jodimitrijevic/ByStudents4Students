package com.example.bystudents4students.ui.chat
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.data.model.Chat.*
import com.example.bystudents4students.data.repository.ChatRepository
import com.example.bystudents4students.data.repository.ChatRepositoryImpl

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val tokenManager: TokenManager
) : ViewModel(){
    private val _uiState = MutableStateFlow<ChatUiState>(ChatUiState.Loading)
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()
    private val _navigationEvent = MutableSharedFlow<ChatNavEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    sealed class ChatNavEvent {
        object NavigateBack : ChatNavEvent()
    }
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _chatDetails = MutableStateFlow<ChatDetails?>(null)
    val chatDetails: StateFlow<ChatDetails?> = _chatDetails.asStateFlow()

    private var activeMeetingId: Int? = null

    private val _restrictedUserIds = MutableStateFlow<Set<Int>>(emptySet())


    private var currentPage = 1

    init {
        observeIncomingMessages()
        observeErrors()
        observeUserLeft()
        observeUpdateSignal()
    }

    fun loadChat(meetingId: Int, isSilent: Boolean = false) {
        activeMeetingId = meetingId
        viewModelScope.launch {

            if (!isSilent) {
                _uiState.value = ChatUiState.Loading
            }

            currentPage = 1


            chatRepository.joinMeeting(meetingId)


            chatRepository.getChatDetails(meetingId)
                .onSuccess { details ->
                    _chatDetails.value = details
                    android.util.Log.d("ChatDetails", "${_chatDetails.value?.meetingID}")

                    loadInitialMessages(meetingId,isSilent)
                }
                .onFailure { error ->
                    val errorMsg = error.message ?: ""


                    if (errorMsg.contains("Forbidden", ignoreCase = true) ||
                        errorMsg.contains("not a member", ignoreCase = true) ||
                        errorMsg.contains("403")) {

                        Log.d("ChatDebug", "Korisnik nije član, iniciram beg sa ekrana.")
                        _navigationEvent.emit(ChatNavEvent.NavigateBack)
                    } else {

                        _uiState.value = ChatUiState.Error(errorMsg)
                    }
                }
        }
    }

    private suspend fun loadInitialMessages(meetingId: Int, isSilent: Boolean) {
        chatRepository.getMessages(meetingId, page = 1, pageSize = 50)
            .onSuccess { response ->

                val blockedIds = response.messages
                    .filter { it.senderImage == "blocked_placeholder" }
                    .map { it.userID }
                    .toSet()
                _restrictedUserIds.value = blockedIds
                _messages.value = response.messages
                _uiState.value = ChatUiState.Success

                val myUserId = tokenManager.getUserId()

                val lastReceivedMessage = response.messages
                    .lastOrNull { it.userID != myUserId }

                if (lastReceivedMessage != null) {
                    chatRepository.markAsRead(meetingId, lastReceivedMessage.id)
                }
            }
            .onFailure { error ->
//                if (!isSilent) {
//                    _uiState.value = ChatUiState.Error(error.message ?: "Failed to load messages")
//                }
                _uiState.value = ChatUiState.Error(error.message ?: "Failed to load messages")
            }
    }

    fun loadMoreMessages(meetingId: Int) {
        val nextPage = currentPage + 1
        viewModelScope.launch {
            chatRepository.getMessages(meetingId, nextPage, 50)
                .onSuccess { response ->
                    if (response.messages.isNotEmpty()) {

                        _messages.value = response.messages + _messages.value
                        currentPage = nextPage
                    }
                }
                .onFailure { error ->

                    android.util.Log.e("ChatViewModel", "Load more failed: ${error.message}")
                }
        }
    }

    fun sendMessage(meetingId: Int, text: String) {
        if (text.isBlank()) return

        val details = _chatDetails.value
        if (details?.isMeetingEnded == true) {
            _uiState.value = ChatUiState.Error("Sastanak je završen, ne možeš slati poruke")
            return
        }
        viewModelScope.launch {
            try {

                if (!chatRepository.isConnected()) {
                    Log.d("ChatDebug", "Konekcija pukla, pokušavam ponovno povezivanje...")
                    chatRepository.joinMeeting(meetingId) // Ponovo se poveži
                }


                chatRepository.sendMessage(meetingId, text.trim())
            } catch (e: Exception) {
                _uiState.value = ChatUiState.Error("Greška pri slanju: ${e.message}")
            }
        }
    }

    fun leaveChat(meetingId: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            chatRepository.leaveChat(meetingId)
                .onSuccess {
                    onSuccess()
                }
                .onFailure { error ->
                    // Handle error
                }
        }
    }

    private fun observeIncomingMessages() {
        viewModelScope.launch {
            chatRepository.messageFlow.collect { newMessage ->
                val myUserId = tokenManager.getUserId()
                android.util.Log.d("ChatDebug", "STIGLA NOVA PORUKA: ${newMessage.text}")

                if (newMessage.senderImage != "blocked_placeholder" &&
                    _restrictedUserIds.value.contains(newMessage.userID)) {


                    _restrictedUserIds.value = _restrictedUserIds.value - newMessage.userID

                    loadChat(newMessage.meetingID, isSilent = true)
                    return@collect
                }

                val isRestricted = _restrictedUserIds.value.contains(newMessage.userID)

                val processedMessage = if (isRestricted) {
                    newMessage.copy(
                        senderName = "Blokiran korisnik",
                        senderImage = "blocked_placeholder"
                    )
                } else {
                    newMessage
                }
                val currentMeetingId = _chatDetails.value?.meetingID
                if (activeMeetingId != null && newMessage.meetingID == currentMeetingId) {
                    _messages.value = _messages.value + processedMessage
                    chatRepository.markAsRead(newMessage.meetingID, newMessage.id)
                    android.util.Log.d("ChatDebug", "Poruka uspešno dodata u listu!")
                }
                else {
                    android.util.Log.d("ChatDebug", "ID-jevi se ne poklapaju: ${newMessage.meetingID} vs $currentMeetingId")
                }
            }
        }
    }

    private fun observeErrors() {
        viewModelScope.launch {
            chatRepository.errorFlow.collect { error ->
                // Ako SignalR javi grešku o članstvu, samo beži
                if (error.contains("not a member", ignoreCase = true) || error.contains("Forbidden")) {
                    _navigationEvent.emit(ChatNavEvent.NavigateBack)
                }
                else if (error.contains("You cannot send messages", ignoreCase = true)) {
                    activeMeetingId?.let { refreshChatDetails(it) }
                    }
                else {
                    _uiState.value = ChatUiState.Error(error)
                    kotlinx.coroutines.delay(3000)
                    if (_uiState.value is ChatUiState.Error) {
                        _uiState.value = ChatUiState.Success
                    }
                }
            }
        }
    }
    private fun observeUserLeft() {
        viewModelScope.launch {
            chatRepository.userLeftFlow.collect { (userId, meetingId) ->
                val currentMeetingId = _chatDetails.value?.meetingID
                if (meetingId == currentMeetingId) {
                    android.util.Log.d("ChatViewModel", "User $userId left meeting $meetingId")
                }
            }
        }
    }
    private fun observeReadStatus() {
        viewModelScope.launch {
            chatRepository.messageReadFlow.collect { (userId, messageId) ->
            }
        }
    }

    private fun observeUpdateSignal() {
        viewModelScope.launch {
            chatRepository.updateChatListFlow.collect {
                activeMeetingId?.let { id ->
                    Log.d("ChatViewModel", "Update signal primljen za meeting: $id")
                    refreshChatDetails(id)
                    loadInitialMessages(id, isSilent = true)
                }
            }
        }
    }

    private fun refreshChatDetails(meetingId: Int) {
        viewModelScope.launch {
            chatRepository.getChatDetails(meetingId)
                .onSuccess { details ->
                    _chatDetails.value = details
                    Log.d("ChatViewModel", "Detalji osveženi. Završen: ${details.isMeetingEnded}")
                }
        }
    }
    fun markAllAsRead(meetingId: Int) {
        viewModelScope.launch {
            val currentMessages = messages.value
            Log.d("ChatDebug", "markAllAsRead pozvan za meeting: $meetingId")
            Log.d("ChatDebug", "Trenutni broj poruka u listi: ${currentMessages.size}")

            val lastMessageId = currentMessages.lastOrNull()?.id

            if (lastMessageId != null) {
                Log.d("ChatDebug", "Slanje markAsRead na server. LastMessageId: $lastMessageId")
                chatRepository.markAsRead(meetingId, lastMessageId)
            } else {
                Log.e("ChatDebug", "Nije moguće označiti kao pročitano jer je lastMessageId NULL (lista prazna?)")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        activeMeetingId?.let { id ->
            chatRepository.leaveMeetingPresence(id)
            Log.d("ChatViewModel", "Korisnik je napustio ekran četa $id. Notifikacije će ponovo stizati.")
        }
    }

}