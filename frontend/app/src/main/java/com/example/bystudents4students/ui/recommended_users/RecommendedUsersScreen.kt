package com.example.bystudents4students.ui.recommended_users

import android.R
import android.R.attr.fontWeight
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.bystudents4students.data.model.Map.NearbyUser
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
    viewModel: RecommendedUsersViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    val selectedUsers = remember { mutableStateListOf<Int>() }

    LaunchedEffect(activityTypeId, gender, interestId) {
        viewModel.loadRecommendedUsers(activityTypeId, gender, interestId,meetingId)
    }

    val slotsToFill = uiState.availableSlots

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
                        navController.navigate(AppDestinations.HOME_ROUTE) {
                            popUpTo(AppDestinations.HOME_ROUTE) { inclusive = true }
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Nazad"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val usersForMap = uiState.users.map { user ->
                            NearbyUser(
                                id = user.userId,
                                firstName = user.firstName,
                                lastName = user.lastName,
                                profileImage = user.profileImage,
                                latitude = user.latitude ?: 0.0,
                                longitude = user.longitude ?: 0.0,
                                distanceKm = 0.0,
                                matchScore = user.matchScore.toInt(),
                                facultyName = user.facultyName,
                                studyProgramName = user.studyProgramName
                            )
                        }
                        navController.currentBackStackEntry?.savedStateHandle?.set("recommended_list", usersForMap)

                        navController.navigate(AppDestinations.MAP_ROUTE)
                    }) {
                        Icon(
                            imageVector = Icons.Default.Map,
                            tint = MaterialTheme.colorScheme.primary,
                            contentDescription = "Prikaži na mapi"
                        )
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
                color = MaterialTheme.colorScheme.surface
            ) {
                Button(
                    onClick = {
                        viewModel.sendJoinRequests(
                            meetingId = meetingId,
                            userIds = selectedUsers.toList()
                        ) { uspeh ->
                            if (uspeh) {
                                selectedUsers.clear()
                                Toast.makeText(context, "Zahtevi su uspešno poslati!", Toast.LENGTH_SHORT).show()
                                navController.navigate(AppDestinations.activeMeetingDetailsRouteWithArg(meetingId)) {
                                    popUpTo(AppDestinations.RECOMMEND_USERS_ROUTE) { inclusive = true }
                                }
                            } else {
                                Toast.makeText(context, "Greška pri slanju zahteva!", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(56.dp),
                    enabled = selectedUsers.isNotEmpty() && selectedUsers.size <= slotsToFill&& !uiState.isLoading,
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage ?: "Greška pri učitavanju",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical  = 8.dp)) {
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