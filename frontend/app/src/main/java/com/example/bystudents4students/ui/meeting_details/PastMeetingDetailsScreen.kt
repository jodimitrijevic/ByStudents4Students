package com.example.bystudents4students.ui.meeting_details

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.bystudents4students.data.model.MeetingParticipantDto
import com.example.bystudents4students.ui.common.BottomBar
import com.example.bystudents4students.ui.common.formatDate
import com.example.bystudents4students.ui.common.formatTime
import com.example.bystudents4students.ui.common.getActivityIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PastMeetingDetailsScreen(
    viewModel: PastMeetingDetailsViewModel = hiltViewModel(),
    navController: NavController,
    onNavigateBack: () -> Unit,
    onParticipantClick: (Int) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadMeetingDetails(viewModel.meetingId)
        viewModel.loadParticipants(viewModel.meetingId)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Detalji prošlog sastanka", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Nazad")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            BottomBar(navController = navController)
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            uiState.meetingDetails?.let { details ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Meeting Info Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = details.title,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // ✅ Prikaži activityTypeName umesto type
//                                StatusBadge(
//                                    icon = getActivityIcon(details.activityTypeName ?: ""),
//                                    text = details.activityTypeName ?: "Opšte"
//                                )
                                StatusBadge(icon = Icons.Default.Groups, text = details.groupType)  // ✅ Prikaži groupType
                            }
                        }
                    }

                    // Details Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            InfoRow(
                                Icons.Default.CalendarToday,
                                formatDate(details.date),
                                "Datum"
                            )
                            InfoRow(
                                Icons.Default.Schedule,
                                "${formatTime(details.timeFrom)} – ${formatTime(details.timeTo)}",
                                "Vreme"
                            )

                            val rawLocation = details.location
                            val isOnline = rawLocation != null && android.util.Patterns.WEB_URL.matcher(
                                rawLocation
                            ).matches()
                            InfoRow(
                                icon = if (isOnline) Icons.Default.Link else Icons.Default.LocationOn,
                                value = rawLocation,
                                label = if (isOnline) "Link do sastanka" else "Lokacija",
                                isLink = isOnline
                            )

                            InfoRow(Icons.Default.Wc, details.gender, "Preferirani pol")

                            if (!details.subject.isNullOrBlank()) {
                                InfoRow(
                                    Icons.AutoMirrored.Filled.MenuBook,
                                    details.subject,
                                    "Predmet"
                                )
                            }
                        }
                    }

                    // Rating Section
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "OCENI UČESNIKE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            if (uiState.isParticipantsLoading) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            } else if (uiState.participants.isEmpty()) {
                                Text("Nema učesnika za ocenjivanje", color = Color.Gray)
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    uiState.participants.forEach { participant ->
                                        if (participant.userId != viewModel.currentUserId) {
                                            val currentRating =
                                                uiState.userRatings[participant.userId]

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
                                                },
                                                onParticipantClick = onParticipantClick
                                            )
                                        }
                                    }
                                }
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
}

@Composable
private fun UserRatingCard(
    participant: MeetingParticipantDto,
    currentRating: Triple<Int, Int, Int>?,
    onRatingSubmit: (Int, Int, Int, Int) -> Unit,
    onParticipantClick: (Int) -> Unit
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
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onParticipantClick(participant.userId) }
            ) {
                if (participant.profileImageUrl.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    AsyncImage(
                        model = participant.profileImageUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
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
            HorizontalDivider()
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
                label = "Tačnost i pouzdanost"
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
                    enabled = communicationRating > 0 && accuracyRating > 0 && teamWorkRating > 0,
                    shape = RoundedCornerShape(12.dp)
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