package com.example.bystudents4students.ui.chatList

import androidx.lifecycle.ViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.repository.ChatRepositoryImpl
import kotlinx.coroutines.launch

class ChatListViewModel @Inject constructor(
    private val chatRepository: ChatRepositoryImpl
) : ViewModel(){
    private val _uiState = MutableStateFlow<ChatListUiState>(ChatListUiState.Loading)
    val uiState: StateFlow<ChatListUiState> = _uiState.asStateFlow()

    init {
        connectToSignalR()
        loadChats()
    }

    private fun connectToSignalR() {
        if (!chatRepository.isConnected()) {
            chatRepository.connect()
        }
    }

    fun loadChats() {
        viewModelScope.launch {
            _uiState.value = ChatListUiState.Loading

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
                    // Handle error (show toast, etc.)
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Don't disconnect here as other screens might be using SignalR
    }
}