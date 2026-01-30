package com.example.bystudents4students.ui.chatList

import com.example.bystudents4students.data.model.Chat.ChatListItem

sealed class ChatListUiState {
    object Loading : ChatListUiState()
    data class Success(val chats: List<ChatListItem>) : ChatListUiState()
    data class Error(val message: String) : ChatListUiState()
}