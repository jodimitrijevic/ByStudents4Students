package com.example.bystudents4students.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun HomeScreen(
    onUserClick: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(Unit) {
        viewModel.loadRecommendedUsers(userId = 1)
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

            when {
                uiState.isLoading -> {
                    LoadingState()
                }

                uiState.errorMessage != null -> {
                    ErrorState(uiState.errorMessage!!)
                }

                else -> {
                    RecommendedUsersList(
                        users = uiState.recommendedUsers,
                        onUserClick = onUserClick
                    )
                }
            }
        }
    }
}
