package com.example.bystudents4students.ui.meeting_update

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.bystudents4students.data.model.MeetingParticipantDto
import com.example.bystudents4students.ui.navigation.AppDestinations
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageParticipantsScreen(
    meetingId: Int,
    navController: NavController,
    viewModel: UpdateMeetingViewModel = hiltViewModel()
) {
    LaunchedEffect(meetingId) {
        viewModel.loadMeeting(meetingId)
        viewModel.loadParticipants(meetingId)
        viewModel.loadRequests(meetingId)
    }

    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Učesnici", "Zahtevi")

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Upravljanje učesnicima", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate(AppDestinations.activeMeetingDetailsRouteWithArg(meetingId)) {
                        popUpTo(AppDestinations.ACTIVE_MEETINGS_ROUTE) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    } }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Nazad")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    indicator = {
                        TabRowDefaults.PrimaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(selectedTab),
                            width = 60.dp,
                            shape = RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        0 -> ParticipantsList(uiState, viewModel, meetingId, navController)
                        1 -> RequestsList(
                            uiState,
                            viewModel,
                            meetingId,
                            navController,
                            uiState.interestId ?: 0
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = {
                            val genderSafe = if (uiState.gender.isBlank()) "Nije bitno" else uiState.gender
                            val encodedGender = URLEncoder.encode(genderSafe, StandardCharsets.UTF_8.toString())
                            val route = AppDestinations.recommendUsersRouteWithArgs(
                                meetingId,
                                uiState.activityTypeId,
                                0,
                                encodedGender,
                                uiState.participantCount
                            )
                            navController.navigate(route)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pozovi korisnike",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ParticipantsList(
    uiState: MeetingUpdateUiState,
    viewModel: UpdateMeetingViewModel,
    meetingId: Int,
    navController: NavController
) {
    if (uiState.participants.isEmpty()) {
        EmptyStateView(Icons.Default.Group, "Nema učesnika")
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.participants) { participant ->
                CompactParticipantRow(
                    participant = participant,
                    adminUserId = uiState.adminUserId,
                    currentUserId = viewModel.currentUserId,
                    actionType = ParticipantActionType.PARTICIPANT,
                    onActionClick = { viewModel.removeParticipant(meetingId, participant.userId) },
                    onProfileClick = {
                        navController.navigate("userProfile/${participant.userId}")
                    }
                )
            }
        }
    }
}

@Composable
fun RequestsList(
    uiState: MeetingUpdateUiState,
    viewModel: UpdateMeetingViewModel,
    meetingId: Int,
    navController: NavController,
    interestId: Int,
) {
    if (uiState.requests.isEmpty()) {
        EmptyStateView(Icons.Default.MarkEmailRead, "Nema poslatih zahteva")
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.requests) { request ->
                CompactParticipantRow(
                    participant = request,
                    adminUserId = uiState.adminUserId,
                    currentUserId = viewModel.currentUserId,
                    actionType = ParticipantActionType.SENT_REQUEST,
                    onActionClick = { viewModel.removeRequest(meetingId, request.userId)
                        viewModel.deleteNotificationOnly(meetingId, request.userId) },
                    onProfileClick = {
                        navController.navigate("userProfile/${request.userId}")
                    }
                )
            }
        }
    }
}

@Composable
fun CompactParticipantRow(
    participant: MeetingParticipantDto,
    adminUserId: Int?,
    currentUserId: Int,
    actionType: ParticipantActionType,
    onActionClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val isThisParticipantAdmin = participant.userId == adminUserId
    val isMe = participant.userId == currentUserId
    val isBanned = participant.status == "Banovan"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(44.dp).clickable { onProfileClick() }) {
                    if (participant.profileImageUrl.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Person,
                                null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    } else {
                        AsyncImage(
                            model = participant.profileImageUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(2.dp)
                            .align(Alignment.BottomEnd)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(statusToColor(participant.status))
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${participant.firstName} ${participant.lastName}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = participant.faculty?.takeIf { it.isNotBlank() }
                            ?: "Nepoznat fakultet",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = participant.university?.takeIf { it.isNotBlank() }
                            ?: "Nepoznat univerzitet",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isBanned) {
                    Text(
                        text = "Banovan",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }

                if (isThisParticipantAdmin) {
                    Icon(
                        Icons.Default.WorkspacePremium,
                        "Admin",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when {
                    isThisParticipantAdmin && isMe -> {
                        Text(
                            text = "TI • ORGANIZATOR",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Black
                        )
                    }
                    isMe -> {
                        Text(
                            text = "TI",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Black
                        )
                    }
                    isThisParticipantAdmin -> {
                        ActionButton(
                            text = "Profil",
                            onClick = onProfileClick,
                            isDestructive = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    else -> {
                        ActionButton(
                            text = "Profil",
                            onClick = onProfileClick,
                            isDestructive = false,
                            modifier = Modifier.weight(1f)
                        )
                        ActionButton(
                            text = when (actionType) {
                                ParticipantActionType.PARTICIPANT -> "Izbaci učesnika"
                                ParticipantActionType.SENT_REQUEST -> "Izbriši zahtev"
                            },
                            onClick = onActionClick,
                            isDestructive = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(icon: ImageVector, text: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
        )
        Spacer(Modifier.height(16.dp))
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

enum class ParticipantActionType {
    PARTICIPANT,
    SENT_REQUEST
}

@Composable
fun ActionButton(
    text: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isDestructive)
        MaterialTheme.colorScheme.error
    else
        MaterialTheme.colorScheme.primary

    val contentColor = if (isDestructive)
        MaterialTheme.colorScheme.onError
    else
        MaterialTheme.colorScheme.onPrimary

    Button(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}
