package com.example.bystudents4students.ui.meeting_details

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.bystudents4students.data.model.MeetingParticipantDto
import com.example.bystudents4students.ui.common.BottomBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PastMeetingDetailsScreen(
    viewModel: PastMeetingDetailsViewModel = hiltViewModel(),
    navController: NavController,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadMeetingDetails(viewModel.meetingId)
        viewModel.loadParticipants(viewModel.meetingId)
    }


    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Detalji prošlog sastanka") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Nazad")
                    }
                }
            )
        },
        bottomBar = {
            BottomBar(navController = navController)
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Meeting Info
                uiState.meetingDetails?.let { details ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Detalji sastanka",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            PastDetailRow("Naziv:", details.title)
                            PastDetailRow("Tip aktivnosti:", details.type)
                            if (!details.subject.isNullOrBlank()) {
                                PastDetailRow("Predmet:", details.subject)
                            }
                            PastDetailRow("Preferirani pol:", details.gender)
                            PastDetailRow("Vreme:", "${details.date}, ${details.timeFrom} - ${details.timeTo}")
                            PastDetailRow("Lokacija:", details.location)
                        }
                    }
                }

                Text(
                    text = "Oceni učesnike",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                if (uiState.isParticipantsLoading) {
                    CircularProgressIndicator()
                } else if (uiState.participants.isEmpty()) {
                    Text("Nema učesnika za ocenjivanje", color = Color.Gray)
                } else {
                    uiState.participants.forEach { participant ->
                        if (participant.userId != viewModel.currentUserId) {
                            val currentRating = uiState.userRatings[participant.userId]

                            UserRatingCard(
                                participant = participant,
                                currentRating = currentRating,
                                onRatingSubmit = { userId, comm, acc, team ->
                                    viewModel.submitRating(
                                        meetingId = viewModel.meetingId,
                                        ratedUserId = userId,
                                        communicationQuality = comm,
                                        accuracyAndReliability = acc,
                                        teamWork = team
                                    )
                                }
                            )
                        }
                    }
                }

                uiState.successMessage?.let {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(
                            text = it,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                uiState.errorMessage?.let {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = it,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UserRatingCard(
    participant: MeetingParticipantDto,
    currentRating: Triple<Int, Int, Int>?,
    onRatingSubmit: (Int, Int, Int, Int) -> Unit
) {
    var communicationRating by remember {
        mutableIntStateOf(currentRating?.first ?: 0)
    }
    var accuracyRating by remember {
        mutableIntStateOf(currentRating?.second ?: 0)
    }
    var teamWorkRating by remember {
        mutableIntStateOf(currentRating?.third ?: 0)
    }

    var hasChanged by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (participant.profileImageUrl.isNullOrBlank()) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp).clip(CircleShape),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    AsyncImage(
                        model = participant.profileImageUrl,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp).clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${participant.firstName} ${participant.lastName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = listOfNotNull(participant.university, participant.faculty)
                            .joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider()
            Spacer(modifier = Modifier.height(16.dp))

            RatingStars(
                rating = communicationRating,
                onRatingChange = {
                    communicationRating = it
                    hasChanged = true
                },
                label = "Kvalitet komunikacije"
            )

            Spacer(modifier = Modifier.height(12.dp))

            RatingStars(
                rating = accuracyRating,
                onRatingChange = {
                    accuracyRating = it
                    hasChanged = true
                },
                label = "Tačnost i pozdanost"
            )

            Spacer(modifier = Modifier.height(12.dp))

            RatingStars(
                rating = teamWorkRating,
                onRatingChange = {
                    teamWorkRating = it
                    hasChanged = true
                },
                label = "Timski rad"
            )

            if (hasChanged || currentRating != null) {
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (communicationRating > 0 && accuracyRating > 0 && teamWorkRating > 0) {
                            onRatingSubmit(
                                participant.userId,
                                communicationRating,
                                accuracyRating,
                                teamWorkRating
                            )
                            hasChanged = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = communicationRating > 0 && accuracyRating > 0 && teamWorkRating > 0
                ) {
                    Text(if (currentRating != null) "Ažuriraj ocenu" else "Oceni")
                }
            }
        }
    }
}

@Composable
private fun RatingStars(
    rating: Int,
    onRatingChange: (Int) -> Unit,
    enabled: Boolean = true,
    label: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 1..5) {
                Icon(
                    imageVector = if (i <= rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = "Ocena $i",
                    tint = if (i <= rating) Color(0xFFFFC107) else Color.Gray,
                    modifier = Modifier
                        .size(32.dp)
                        .clickable(enabled = enabled) {
                            onRatingChange(i)
                        }
                )
            }

            if (rating > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$rating/5",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun PastDetailRow(label: String, value: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = value ?: "N/A",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray
        )
    }
}