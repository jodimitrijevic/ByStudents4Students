package com.example.bystudents4students.ui.meeting_details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import com.example.bystudents4students.ui.common.BottomBar
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavController
import com.example.bystudents4students.data.model.MeetingParticipantDto
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.ui.common.getActivityIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeetingDetailsScreen(
    viewModel: DetailsViewModel = hiltViewModel(),
    navController: NavController,
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    fromNotification: Boolean = false,
    notificationId: Int = -1
) {
    val meeting by viewModel.meeting.collectAsState()
    val admin by viewModel.adminProfile.collectAsState()
    val participants by viewModel.participants.collectAsState()
    val interestName by viewModel.interestName.collectAsState()
    val subjectName by viewModel.subjectName.collectAsState()
    val canEdit by viewModel.canEdit.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    var isLeaving by remember { mutableStateOf(false) }
    var leaveError by remember { mutableStateOf<String?>(null) }
    val isMember by viewModel.isMember.collectAsState()
    var isJoining by remember { mutableStateOf(false) }
    val isFinished by viewModel.isFinished.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadMeetingDetails()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Detalji sastanka", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Nazad")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = { BottomBar(navController = navController) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->

        if (isLoading) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues), contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        if (error != null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues), contentAlignment = Alignment.Center
            ) {
                Text("Došlo je do greške: $error", color = MaterialTheme.colorScheme.error)
            }
            return@Scaffold
        }

        meeting?.let { details ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    AdminInfo(admin = admin, modifier = Modifier.padding(16.dp))
                }

                Spacer(Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = details.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))

                        ActivityTypeRow(interestName, Modifier.padding(bottom = 12.dp))

                        if (!subjectName.isNullOrEmpty()) {
                            DetailRow(label = "Predmet:", value = subjectName)
                        }

                        DetailRow(label = "Pol:", value = details.gender)
                        DetailRow(label = "Datum:", value = details.date)
                        DetailRow(label = "Vreme:", value = "${details.timeFrom} - ${details.timeTo}")
                        DetailRow(label = "Lokacija:", value = details.location)
                        DetailRow(label = "Tip grupe:", value = details.groupType)
                        DetailRow(label = "Broj učesnika:", value = details.participantCount.toString())
                    }
                }

                Spacer(Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Učesnici (${participants.size}):",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(12.dp))

                        if (participants.isEmpty()) {
                            Text("Nema učesnika.", style = MaterialTheme.typography.bodyMedium)
                        } else {
                            Column {
                                participants.forEach { participant ->
                                    ParticipantItem(participant)
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                if (canEdit) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Button(
                            onClick = { onEditClick(details.id) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Uredi sastanak",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Uredi sastanak")
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (isFinished) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth(0.8f)
                                ) {
                                    Text(
                                        text = "Sastanak je završen",
                                        modifier = Modifier.padding(12.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (isMember) {
                                        Button(
                                            onClick = {
                                                isLeaving = true
                                                viewModel.leaveMeeting(
                                                    details.id, viewModel.currentUserId,
                                                    onSuccess = {
                                                        isLeaving = false
                                                        viewModel.loadMeetingDetails()
                                                    },
                                                    onError = { isLeaving = false; leaveError = it }
                                                )
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(
                                                    0xFFD32F2F
                                                )
                                            ),
                                            enabled = !isLeaving,
                                            modifier = Modifier.fillMaxWidth(0.8f)
                                        ) {
                                            if (isLeaving) {
                                                CircularProgressIndicator(
                                                    color = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            } else {
                                                Text("Napusti sastanak")
                                            }
                                        }
                                    } else {
                                        if(fromNotification)
                                        {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(0.9f),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = {
                                                        viewModel.rejectInvitation(
                                                            meetingId = details.id,
                                                            notificationId = notificationId,
                                                            onSuccess = { onNavigateBack() }
                                                        ) },
                                                    modifier = Modifier.weight(1f),
                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                                    border = ButtonDefaults.outlinedButtonBorder.copy(
                                                        brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.error)
                                                    )
                                                ) {
                                                    Text("Odbij")
                                                }
                                                Button(
                                                    onClick = {
                                                        isJoining = true
                                                        viewModel.acceptInvitation(
                                                            meetingId = details.id,
                                                            notificationId = notificationId,
                                                            onSuccess = { isJoining = false },
                                                            onError = {
                                                                isJoining = false
                                                                leaveError = it
                                                            }
                                                        )
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                    shape = RoundedCornerShape(8.dp),
                                                    enabled = !isJoining
                                                ) {
                                                    if (isJoining) {
                                                        CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                                                    } else {
                                                        Text("Prihvati")
                                                    }
                                                }
                                            }
                                        }
                                        else{
                                            Button(
                                                onClick = {
                                                    isJoining = true
                                                    viewModel.joinMeeting(
                                                        onSuccess = { isJoining = false },
                                                        onError = { isJoining = false; leaveError = it }
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.primary
                                                ),
                                                enabled = !isJoining,
                                                modifier = Modifier.fillMaxWidth(0.8f)
                                            ) {
                                                if (isJoining) {
                                                    CircularProgressIndicator(
                                                        color = Color.White,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                } else {
                                                    Text("Prijavi se na sastanak")
                                                }
                                            }
                                        }

                                    }
                                    leaveError?.let { error ->
                                        Text(
                                            text = error,
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(top = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } ?: Box(
            Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Text("Nema dostupnih detalja o sastanku.")
        }
    }
}

@Composable
fun AdminInfo(admin: UserProfile?, modifier: Modifier = Modifier) {
    val profileImageUrl = remember(admin?.imageUrl) {
        admin?.imageUrl.takeIf { !it.isNullOrBlank() }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {

        Box(modifier = Modifier.size(72.dp)) {

            if (profileImageUrl == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Default admin icon",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(40.dp)
                    )
                }
            } else {
                AsyncImage(
                    model = profileImageUrl,
                    contentDescription = "Profilna slika admina",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(statusToColor(admin?.status))
                    .align(Alignment.BottomEnd)
                    .offset(x = (-2).dp, y = (-2).dp)
            )
        }

        Spacer(Modifier.width(16.dp))

        Column {
            Text(
                text = "${admin?.firstName ?: "Nepoznat"} ${admin?.lastName ?: ""}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            if (!admin?.universityName.isNullOrEmpty()) {
                Text(
                    text = admin.universityName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!admin?.facultyName.isNullOrEmpty()) {
                Text(
                    text = admin.facultyName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(130.dp)
        )
        Text(
            text = value ?: "Nije specificirano",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ActivityTypeRow(activityName: String?, modifier: Modifier = Modifier) {
    val icon = getActivityIcon(activityName)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = activityName ?: "Tip aktivnosti",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = activityName ?: "Nepoznat tip aktivnosti",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ParticipantItem(participant: MeetingParticipantDto) {
    LaunchedEffect(participant.profileImageUrl) {
        android.util.Log.d(
            "PARTICIPANT_IMAGE",
            "UserId=${participant.userId}, imageUrl='${participant.profileImageUrl}'"
        )
    }

    val profileImageUrl = remember(participant.profileImageUrl) {
        participant.profileImageUrl.takeIf { !it.isNullOrBlank() }
    }

    val painter = rememberAsyncImagePainter(model = profileImageUrl)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Box(modifier = Modifier.size(48.dp)) {

                if (profileImageUrl == null || painter.state is AsyncImagePainter.State.Error) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Default avatar",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                } else {
                    AsyncImage(
                        model = profileImageUrl,
                        contentDescription = "${participant.firstName} ${participant.lastName}",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }

                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(statusToColor(participant.status))
                        .align(Alignment.BottomEnd)
                        .offset(x = (-2).dp, y = (-2).dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "${participant.firstName} ${participant.lastName}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = participant.university?.takeIf { it.isNotBlank() }
                        ?: "Nepoznato univerzitet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = participant.faculty?.takeIf { it.isNotBlank() }
                        ?: "Nepoznat fakultet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

fun statusToColor(status: String?): Color {
    return when (status) {
        "Dostupan za učenje" -> Color(0xFF2196F3)
        "Dostupan za kafu/druženje" -> Color(0xFF4CAF50)
        "Nedostupan" -> Color(0xFFD32F2F)
        else -> Color.Gray
    }
}