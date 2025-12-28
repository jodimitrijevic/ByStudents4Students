package com.example.bystudents4students.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.bystudents4students.ui.navigation.AppDestinations

enum class NavItemType {
    TAB,
    ACTION
}

sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String,
    val type: NavItemType = NavItemType.TAB
) {
    object Home : BottomNavItem(
        route = AppDestinations.HOME_ROUTE,
        icon = Icons.Default.Home,
        label = "Početna"
    )

    object Messages : BottomNavItem(
        route = "messages",
        icon = Icons.Default.Chat,
        label = "Poruke"
    )

    object Create : BottomNavItem(
        route = "create",
        icon = Icons.Default.AddCircle,
        label = "Kreiraj",
        type = NavItemType.ACTION
    )

    object Profile : BottomNavItem(
        route = AppDestinations.MY_PROFILE_ROUTE,
        icon = Icons.Default.Person,
        label = "Profil"
    )
}