package com.example.bystudents4students.ui.recommended_users

import android.R
import android.R.attr.fontWeight
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.bystudents4students.data.model.Map.NearbyUser
import com.example.bystudents4students.ui.filter_page.SharedFilterViewModel
import com.example.bystudents4students.ui.navigation.AppDestinations

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecommendUsersScreen(
    navController: NavController,
    meetingId: Int,
    activityTypeId: Int,
    gender: String,
    interestId: Int,
    maxParticipants: Int,
    viewModel: RecommendedUsersViewModel = hiltViewModel(),
    sharedFilterViewModel: SharedFilterViewModel
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filters by sharedFilterViewModel.filters.collectAsState()

    val selectedUsers = remember { mutableStateListOf<Int>() }

    var pendingNavigationToDetails by remember { mutableStateOf(false) }

    LaunchedEffect(activityTypeId, gender, interestId, filters, maxParticipants) {
        viewModel.setFilters(filters)

        if (filters != null) {
            viewModel.loadAllUsersWithFilters(filters!!, meetingId, maxParticipants)
        } else {
            viewModel.loadRecommendedUsers(activityTypeId, gender, interestId, meetingId)
        }
    }

    val slotsToFill = uiState.availableSlots

    DisposableEffect(Unit) {
        onDispose {
            sharedFilterViewModel.clearFilters()
        }
    }

    LaunchedEffect(pendingNavigationToDetails) {
        if (pendingNavigationToDetails) {
            kotlinx.coroutines.delay(100)
            navController.navigate(AppDestinations.activeMeetingDetailsRouteWithArg(meetingId))
            pendingNavigationToDetails = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(
                    text = "Preporučeni korisnici",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )},
                navigationIcon = {
                    IconButton(onClick = {
                        val hasDetailsInStack = navController.backQueue.any { entry ->
                            entry.destination.route?.contains("active_meeting_details") == true
                        }

                        if (hasDetailsInStack) {
                            while (navController.currentBackStackEntry?.destination?.route?.contains("active_meeting_details") == false) {
                                if (!navController.popBackStack()) break
                            }
                        } else {
                            navController.navigate(AppDestinations.HOME_ROUTE) {
                                popUpTo(0) { inclusive = true }
                            }
                            pendingNavigationToDetails = true
                        }
                    }){
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Nazad"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        navController.navigate(
                            AppDestinations.mapRouteForInvite(
                                meetingId = meetingId,
                                activityTypeId = activityTypeId,
                                interestId = interestId,
                                gender = gender,
                                maxParticipants = maxParticipants
                            )
                        )
                    }) {
                        Icon(
                            imageVector = Icons.Default.Map,
                            tint = MaterialTheme.colorScheme.primary,
                            contentDescription = "Prikaži na mapi"
                        )
                    }

                    IconButton(onClick = {
                        navController.navigate(AppDestinations.FILTER_ROUTE)
                    }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            tint = MaterialTheme.colorScheme.primary,
                            contentDescription = "Filter"
                        )
                    }

                    if (filters != null) {
                        TextButton(
                            onClick = {
                                sharedFilterViewModel.clearFilters()
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.secondary
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .padding(end = 4.dp)
                        ) {
                            Text("Poništi filtere",style = MaterialTheme.typography.labelMedium)
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Button(
                    onClick = {
                        Log.d("PROVERA", "Slanje zahteva za meeting: $meetingId")
                        viewModel.sendJoinRequests(
                            meetingId = meetingId,
                            userIds = selectedUsers.toList()
                        ) { uspeh ->
                            if (uspeh) {
                                selectedUsers.clear()

                                val hasDetailsInStack = navController.backQueue.any { entry ->
                                    entry.destination.route?.contains("active_meeting_details") == true
                                }

                                if (hasDetailsInStack) {
                                    while (navController.currentBackStackEntry?.destination?.route?.contains("active_meeting_details") == false) {
                                        if (!navController.popBackStack()) break
                                    }
                                } else {
                                    navController.navigate(AppDestinations.HOME_ROUTE) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                    pendingNavigationToDetails = true
                                }
                            }else {
                                Toast.makeText(context, "Greška pri slanju zahteva!", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(56.dp),
                    enabled = !uiState.isLoading &&
                            selectedUsers.isNotEmpty() &&
                            slotsToFill > 0 &&
                            selectedUsers.size <= slotsToFill,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Pošalji zahtev ${selectedUsers.size}/$slotsToFill")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { query -> viewModel.setSearchQuery(query) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Pretraži korisnike po imenu...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search Icon")
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearSearch() }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear Search")
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(28.dp)
            )

            Box(modifier = Modifier.weight(1f)) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else if (uiState.errorMessage != null) {
                    if (uiState.errorMessage != null) {
                        Text(
                            text = uiState.errorMessage ?: "Greška pri učitavanju",
                            modifier = Modifier
                                .align(Alignment.Center)
                                .fillMaxWidth(),
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical  = 8.dp)
                    ) {
                        items(uiState.users) { user ->
                            val isSelected = selectedUsers.contains(user.userId)
                            val canSelectMore = selectedUsers.size < slotsToFill

                            UserRecommendationItem(
                                user = user,
                                isSelected = isSelected,
                                isEnabled = isSelected || canSelectMore,
                                onCheckedChange = { isChecked ->
                                    if (isChecked) {
                                        if (selectedUsers.size < slotsToFill) {
                                            selectedUsers.add(user.userId)
                                        }
                                    } else {
                                        selectedUsers.remove(user.userId)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}