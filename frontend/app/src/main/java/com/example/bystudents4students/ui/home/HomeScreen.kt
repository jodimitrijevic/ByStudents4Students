@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.bystudents4students.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun HomeScreen(
    userId: Int,                       // 👈 BITNO
    onUserClick: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(userId) {
        viewModel.loadRecommendedUsers(userId)
    }

    Scaffold(
        topBar = {
            HomeTopBar(userName = "Ana Petrović")
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            HomeTabs(
                selectedTab = uiState.selectedTab,
                onTabSelected = viewModel::onTabSelected
            )

            when {
                uiState.isLoading -> {
                    LoadingState()
                }

                uiState.error != null -> {
                    ErrorState(uiState.error!!)
                }

                uiState.selectedTab == HomeTab.RECOMMENDED -> {
                    RecommendedUsersList(
                        users = uiState.users,
                        onUserClick = onUserClick
                    )
                }

                else -> {
                    PublicMeetingsPlaceholder()
                }
            }
        }
    }
}
