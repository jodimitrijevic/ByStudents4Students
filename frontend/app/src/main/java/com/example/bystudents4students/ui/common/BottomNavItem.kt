package com.example.bystudents4students.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.bystudents4students.ui.navigation.AppDestinations

sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String,
) {
    object Home : BottomNavItem(
        route = AppDestinations.HOME_ROUTE,
        icon = Icons.Default.Home,
        label = "Početna"
    )

    object Messages : BottomNavItem(
        route = AppDestinations.CHAT_LIST_ROUTE,
        icon = Icons.AutoMirrored.Filled.Chat,
        label = "Poruke"
    )

    object Create : BottomNavItem(
        route = AppDestinations.CREATE_MEETING_ROUTE,
        icon = Icons.Default.AddCircle,
        label = "Kreiraj"
    )

    object Profile : BottomNavItem(
        route = AppDestinations.MY_PROFILE_ROUTE,
        icon = Icons.Default.Person,
        label = "Profil"
    )
}