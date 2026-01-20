package com.example.bystudents4students.ui.chatList

import androidx.lifecycle.ViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.repository.ChatRepository
import com.example.bystudents4students.data.repository.ChatRepositoryImpl
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
@HiltViewModel
class ChatListViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel(){
    private val _uiState = MutableStateFlow<ChatListUiState>(ChatListUiState.Loading)
    val uiState: StateFlow<ChatListUiState> = _uiState.asStateFlow()
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    init {
        connectToSignalR()
        loadChats()
        observeAutoJoinMeeting()
        observeNewMessages()
        observeUserLeft()
        observeUpdateSignal()
    }

    fun refreshChats() {
        viewModelScope.launch {
            _isRefreshing.value = true
            loadChats()
            delay(500)
            _isRefreshing.value = false
        }
    }

    private fun connectToSignalR() {
        if (!chatRepository.isConnected()) {
            chatRepository.connect()
        }
    }

    private fun observeAutoJoinMeeting() {
        viewModelScope.launch {
            chatRepository.joinMeetingGroupFlow.collect { meetingId ->
                android.util.Log.d("ChatListViewModel", "Auto-joined meeting $meetingId")
                loadChats()
            }
        }
    }

    private fun observeUpdateSignal() {
        viewModelScope.launch {
            chatRepository.updateChatListFlow.collect {
                android.util.Log.d("ChatListViewModel", "Stigao UpdateChatList signal, osvežavam...")
                loadChats(isSilent = true)
            }
        }
    }
    fun loadChats(isSilent: Boolean = false) {
        viewModelScope.launch {
            if (!isSilent && _uiState.value !is ChatListUiState.Success) {
                _uiState.value = ChatListUiState.Loading
            }
            connectToSignalR();

            chatRepository.getMyChats()
                .onSuccess { chats ->
                    _uiState.value = ChatListUiState.Success(chats)
                }
                .onFailure { error ->
                    _uiState.value = ChatListUiState.Error(error.message ?: "Unknown error")
                }
        }
    }

    fun leaveChat(meetingId: Int) {
        viewModelScope.launch {
            chatRepository.leaveChat(meetingId)
                .onSuccess {
                    loadChats()
                }
                .onFailure { error ->
                    android.util.Log.e("ChatListViewModel", "Failed to leave chat: ${error.message}")
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Don't disconnect here as other screens might be using SignalR
    }
    // U ChatListViewModel.kt
    fun onResume() {
        connectToSignalR()
        loadChats(isSilent = true)
    }
    private fun observeNewMessages() {
        viewModelScope.launch {
            chatRepository.messageFlow.collect { newMessage ->
                // Osvežava listu kada stigne nova poruka
                loadChats()
            }
        }
    }

    private fun observeUserLeft() {
        viewModelScope.launch {
            chatRepository.userLeftFlow.collect { (userId, meetingId) ->
                loadChats()
            }
        }
    }

    fun resetUnreadCount(meetingId: Int) {
        val currentState = _uiState.value
        if (currentState is ChatListUiState.Success) {
            val updatedChats = currentState.chats.map { chat ->
                if (chat.meetingID == meetingId) {
                    chat.copy(unreadCount = 0)
                } else {
                    chat
                }
            }
            _uiState.value = ChatListUiState.Success(updatedChats)
        }
    }
}