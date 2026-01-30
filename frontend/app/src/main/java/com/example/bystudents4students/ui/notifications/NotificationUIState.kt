package com.example.bystudents4students.ui.notifications

import com.example.bystudents4students.data.model.appNotification.AppNotificationView

data class NotificationsUiState(
    val notifications: List<AppNotificationView> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)