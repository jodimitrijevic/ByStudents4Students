package com.example.bystudents4students.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bystudents4students.ui.my_profile.MyProfileScreen
import com.example.bystudents4students.ui.blocked_users.BlockedUsersScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = AppDestinations.MY_PROFILE_ROUTE
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // 1. Ruta za Moj Profil
        composable(AppDestinations.MY_PROFILE_ROUTE) {
            MyProfileScreen(
                onNavigateToBlockedUsers = {
                    navController.navigate(AppDestinations.BLOCKED_USERS_ROUTE)
                }
            )
        }

        // 2. Ruta za Blokirane Korisnike
        composable(AppDestinations.BLOCKED_USERS_ROUTE) {
            BlockedUsersScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // ... ostale rute (Početna, Poruke, Kreiraj)
    }
}