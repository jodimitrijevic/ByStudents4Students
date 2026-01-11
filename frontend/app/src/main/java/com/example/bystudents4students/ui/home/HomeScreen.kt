package com.example.bystudents4students.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bystudents4students.ui.filter.SharedFilterViewModel
import androidx.navigation.NavController
import com.example.bystudents4students.ui.common.BottomBar

@Composable
fun HomeScreen(
    sharedFilterViewModel: SharedFilterViewModel,
    navController : NavController,
    onUserClick: (Int) -> Unit,
    onFilterClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val filters by sharedFilterViewModel.filters.collectAsState()

     LaunchedEffect(filters) {
        viewModel.setFilters(filters)
    }


    Scaffold(
        topBar = {
            HomeTopBar(
                userName = uiState.currentUser?.let {listOfNotNull(it.firstName, it.lastName).joinToString(" ")} ?: "Trenutni korisnik",
                userProfileImage = uiState.currentUser?.imageUrl,
                onFilterClick = onFilterClick,
                onNotificationsClick =   { navController.navigate("notifications") },
                actions = {
                    if (filters != null) {
                        OutlinedButton(
                            onClick = { sharedFilterViewModel.clearFilters() },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .height(36.dp)
                                .padding(end = 8.dp)
                        ) {
                            Text("Poništi filtere")
                        }
                    }
                }
            )
        },
        bottomBar = {BottomBar(navController)}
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
                    if (uiState.recommendedUsers.isEmpty()) {
                        if(uiState.errorMessage != null){
                            ErrorState(uiState.errorMessage!!)
                        }else{
                            EmptyState()
                        }
                    } else {
                        RecommendedUsersList(
                            users = uiState.recommendedUsers,
                            onUserClick = onUserClick
                        )
                    }
                }
            }
        }
    }
}
