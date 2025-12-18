@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.bystudents4students.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bystudents4students.data.model.RecommendedUser

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onUserClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadRecommendedUsers(userId = 3)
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