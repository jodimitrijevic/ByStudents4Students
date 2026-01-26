package com.example.bystudents4students.ui.home

import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.foundation.BorderStroke
import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bystudents4students.ui.filter_page.SharedFilterViewModel
import androidx.navigation.NavController
import com.example.bystudents4students.ui.common.BottomBar
import com.example.bystudents4students.ui.meeting_filter.SharedMeetingFilterViewModel
import com.example.bystudents4students.ui.navigation.AppDestinations

@Composable
fun HomeScreen(
    sharedFilterViewModel: SharedFilterViewModel,
    sharedMeetingFilterViewModel: SharedMeetingFilterViewModel,
    navController : NavController,
    onUserClick: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val uiState by viewModel.uiState.collectAsState()
    val filters by sharedFilterViewModel.filters.collectAsState()
    val meetingFilters by sharedMeetingFilterViewModel.filters.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    LaunchedEffect(navBackStackEntry, filters, meetingFilters) {
        viewModel.setFilters(filters)
        viewModel.setMeetingFilters(meetingFilters)

        viewModel.loadCurrentUser()

        if (filters != null) {
            viewModel.loadFilteredRecommendedUsers(filters!!)
        } else {
            viewModel.loadRecommendedUsers()
        }

        if (meetingFilters != null) {
            viewModel.loadFilteredRecommendedMeetings(meetingFilters!!)
        } else {
            viewModel.loadRecommendedMeetings()
        }
    }

    val context = LocalContext.current
    var backPressedTime by remember { mutableLongStateOf(0L) }

    BackHandler {
        val currentTime = System.currentTimeMillis()
        if (currentTime - backPressedTime < 2000) {
            (context as? Activity)?.finish()
        } else {
            Toast.makeText(context, "Kliknite još jednom za izlaz", Toast.LENGTH_SHORT).show()
            backPressedTime = currentTime
        }
    }


    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeTopBar(
                userName = uiState.currentUser?.let {listOfNotNull(it.firstName, it.lastName).joinToString(" ")} ?: "Trenutni korisnik",
                userProfileImage = uiState.currentUser?.imageUrl,
                onFilterClick = {
                    when (uiState.activeTab) {
                        HomeTab.RECOMMENDED ->
                            navController.navigate(AppDestinations.FILTER_ROUTE)

                        HomeTab.PUBLIC_MEETINGS ->
                            navController.navigate(AppDestinations.MEETING_FILTER_ROUTE)
                    }
                },
                onNotificationsClick =   { navController.navigate("notifications") },
                actions = {
                    when (uiState.activeTab) {
                        HomeTab.RECOMMENDED -> {
                            if (filters != null) {
                                TextButton(
                                    onClick = { sharedFilterViewModel.clearFilters() },
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = MaterialTheme.colorScheme.secondary
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.padding(end = 4.dp)
                                ) {
                                    Text("Poništi filtere", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                        HomeTab.PUBLIC_MEETINGS -> {
                            if (meetingFilters != null) {
                                TextButton(
                                    onClick = { sharedMeetingFilterViewModel.clearFilters() },
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = MaterialTheme.colorScheme.secondary
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.padding(end = 4.dp)
                                ) {
                                    Text("Poništi filtere", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                },
                onMapClick = { navController.navigate(AppDestinations.MAP_ROUTE) }
            )
        },
        bottomBar = {BottomBar(navController)}
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Surface(
                shadowElevation = 3.dp,
                tonalElevation = 3.dp,
                color = MaterialTheme.colorScheme.surface
            ){
                TabRow(
                    selectedTabIndex = uiState.activeTab.ordinal,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    indicator = { tabPositions ->
                        TabRowDefaults.Indicator(
                            modifier = Modifier
                                .tabIndicatorOffset(tabPositions[uiState.activeTab.ordinal])
                                .padding(horizontal = 32.dp)
                                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)),
                            height = 4.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    divider = {}
                ) {
                    Tab(
                        selected = uiState.activeTab == HomeTab.RECOMMENDED,
                        onClick = { viewModel.setActiveTab(HomeTab.RECOMMENDED) },
                        text = {
                            Text("Preporučeni korisnici",
                                style = if (uiState.activeTab == HomeTab.RECOMMENDED)
                                    MaterialTheme.typography.titleMedium
                                else
                                    MaterialTheme.typography.titleSmall)}
                    )
                    Tab(
                        selected = uiState.activeTab == HomeTab.PUBLIC_MEETINGS,
                        onClick = {
                            viewModel.setActiveTab(HomeTab.PUBLIC_MEETINGS)
                        },
                        text = { Text("Javni sastanci",
                            style = if (uiState.activeTab == HomeTab.PUBLIC_MEETINGS)
                                MaterialTheme.typography.titleMedium
                            else
                                MaterialTheme.typography.titleSmall)
                        }
                    )
                }
            }

            // SEARCH POLJE - prikazuje se samo na RECOMMENDED tabu
            if (uiState.activeTab == HomeTab.RECOMMENDED) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(28.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Pretraži korisnike po imenu...") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.clearSearch() }) {
                                    Icon(
                                        Icons.Default.Clear,
                                        contentDescription = "Clear search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp)
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when(uiState.activeTab) {
                    HomeTab.RECOMMENDED -> {
                        if(uiState.isLoadingUsers){
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                        } else {
                            if (uiState.recommendedUsers.isEmpty()) EmptyState()
                            else RecommendedUsersList(uiState.recommendedUsers, onUserClick)
                        }
                    }
                    HomeTab.PUBLIC_MEETINGS -> {
                        if(uiState.isLoadingMeetings){
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                        } else {
                            if (uiState.recommendedMeetings.isEmpty()) EmptyState()
                            else RecommendedMeetingsList(
                                meetings = uiState.recommendedMeetings,
                                onMeetingClick = { meetingId ->
                                    navController.navigate(AppDestinations.activeMeetingDetailsRouteWithArg(meetingId))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}