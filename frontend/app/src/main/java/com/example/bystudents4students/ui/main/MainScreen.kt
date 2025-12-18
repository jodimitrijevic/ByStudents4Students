@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.bystudents4students.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun HomeScreen(
    onUserClick: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadRecommendedUsers(userId = 3)
    }

    Scaffold(
        topBar = {
            HomeTopBar(userName = "Ana Petrović")
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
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
                    ErrorState(message = uiState.error!!)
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