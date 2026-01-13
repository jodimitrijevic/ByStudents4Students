package com.example.bystudents4students.ui.chat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.Chat.*
import com.example.bystudents4students.data.repository.ChatRepositoryImpl

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepositoryImpl
) : ViewModel(){
    private val _uiState = MutableStateFlow<ChatUiState>(ChatUiState.Loading)
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _chatDetails = MutableStateFlow<ChatDetails?>(null)
    val chatDetails: StateFlow<ChatDetails?> = _chatDetails.asStateFlow()

    init {
        observeIncomingMessages()
        observeErrors()
    }

    fun loadChat(meetingId: Int) {
        viewModelScope.launch {
            _uiState.value = ChatUiState.Loading

            // Join meeting via SignalR
            chatRepository.joinMeeting(meetingId)

            // Load chat details and messages
            chatRepository.getChatDetails(meetingId)
                .onSuccess { details ->
                    _chatDetails.value = details
                    _messages.value = details.messages
                    _uiState.value = ChatUiState.Success
                }
                .onFailure { error ->
                    _uiState.value = ChatUiState.Error(error.message ?: "Unknown error")
                }
        }
    }

    fun sendMessage(meetingId: Int, text: String) {
        if (text.isBlank()) return

        viewModelScope.launch {
            chatRepository.sendMessage(meetingId, text.trim())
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
                // Add new message to the list
                _messages.value = _messages.value + newMessage
            }
        }
    }

    private fun observeErrors() {
        viewModelScope.launch {
            chatRepository.errorFlow.collect { error ->
                _uiState.value = ChatUiState.Error(error)
            }
        }
    }

    fun loadMoreMessages(meetingId: Int, page: Int) {
        viewModelScope.launch {
            chatRepository.getMessages(meetingId, page)
                .onSuccess { olderMessages ->
                    // Prepend older messages
                    _messages.value = olderMessages + _messages.value
                }
        }
    }
}