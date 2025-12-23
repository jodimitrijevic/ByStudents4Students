package com.example.bystudents4students.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bystudents4students.ui.filter.SharedFilterViewModel

@Composable
fun HomeScreen(
    onUserClick: (Int) -> Unit,
    onFilterClick: () -> Unit,
    sharedFilterViewModel: SharedFilterViewModel,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val filters by sharedFilterViewModel.filters.collectAsState()

     LaunchedEffect(filters) {
        if (filters != null) {
            viewModel.loadFilteredRecommendedUsers(
                userId = 1,
                filters = filters!!
            )
        } else {
            viewModel.loadRecommendedUsers(userId = 1)
        }
    }


    Scaffold(
        topBar = {
            HomeTopBar(
                userName = "Ana Petrović",
                onFilterClick = onFilterClick
            )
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
