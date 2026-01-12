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
import com.example.bystudents4students.ui.navigation.AppDestinations
import kotlinx.coroutines.flow.update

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
            TabRow(
                selectedTabIndex = uiState.activeTab.ordinal,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = uiState.activeTab == HomeTab.RECOMMENDED,
                    onClick = { viewModel.setActiveTab(HomeTab.RECOMMENDED) },
                    text = { Text("Preporučeni korisnici") }
                )
                Tab(
                    selected = uiState.activeTab == HomeTab.PUBLIC_MEETINGS,
                    onClick = {
                        viewModel.setActiveTab(HomeTab.PUBLIC_MEETINGS)
                        viewModel.loadRecommendedMeetings()
                    },
                    text = { Text("Javni sastanci") }
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                when(uiState.activeTab) {
                    HomeTab.RECOMMENDED -> {
                        if (uiState.recommendedUsers.isEmpty()) EmptyState()
                        else RecommendedUsersList(uiState.recommendedUsers, onUserClick)
                    }
                    HomeTab.PUBLIC_MEETINGS -> {
                        if (uiState.recommendedMeetings.isEmpty()) EmptyState()
                        else RecommendedMeetingsList(
                            meetings = uiState.recommendedMeetings,
                            onMeetingClick = { meetingId ->
                                navController.navigate(AppDestinations.activeMeetingDetailsRouteWithArg(meetingId)) }
                        )
                    }
                }
            }
        }
    }
}
