package com.example.bystudents4students.ui.meeting_details

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.bystudents4students.ui.common.BottomBar
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.bystudents4students.data.model.MeetingParticipantDto
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.ui.common.formatDate
import com.example.bystudents4students.ui.common.formatTime
import com.example.bystudents4students.ui.common.getActivityIcon
import com.example.bystudents4students.ui.navigation.AppDestinations

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MeetingDetailsScreen(
    viewModel: DetailsViewModel = hiltViewModel(),
    navController: NavController,
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onParticipantClick: (Int) -> Unit,
    fromNotification: Boolean = false,
    notificationId: Int = -1
) {
    val uiState by viewModel.uiState.collectAsState()

    var isJoining by remember { mutableStateOf(false) }
    var isLeaving by remember { mutableStateOf(false) }
    //var leaveError by remember { mutableStateOf<String?>(null) }

    val blockedUserIds by remember { derivedStateOf { uiState.blockedUserIds } }
    val usersWhoBlockedMeIds by remember { derivedStateOf { uiState.usersWhoBlockedMeIds } }

    LaunchedEffect(uiState.admin?.id) {
        uiState.admin?.id?.let { id ->
            viewModel.checkAdminStatus(id)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.refreshMeetingDetails()
    }

    LaunchedEffect(uiState.meeting, uiState.isFinished) {
        val meeting = uiState.meeting
        if (fromNotification && notificationId != -1 && meeting != null) {

            if (uiState.isFinished) {
                viewModel.deleteNotification(notificationId)
                return@LaunchedEffect
            }

            val isPublic = !meeting.type.contains("Privatni sastanak", ignoreCase = true)

            if (isPublic) {
                viewModel.rejectInvitation(
                    meetingId = meeting.id,
                    notificationId = notificationId,
                    onSuccess = {
                        Log.d("CLEANUP", "Javni sastanak: Notifikacija i zahtev su obrisani.")
                    }
                )
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Detalji sastanka", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { BottomBar(navController) }
    ) { innerPadding ->

        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        //val isRevoked = leaveError?.contains("opozvan poziv", ignoreCase = true) == true

//        if (isRevoked) {
//            Box(
//                Modifier
//                    .fillMaxSize()
//                    .padding(innerPadding),
//                contentAlignment = Alignment.Center
//            ) {
//                Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                    Icon(
//                        Icons.Default.Groups,
//                        contentDescription = null,
//                        modifier = Modifier.size(64.dp),
//                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.3f)
//                    )
//                    Spacer(Modifier.height(16.dp))
//                    Text(
//                        text = "Admin je opozvao poziv.",
//                        style = MaterialTheme.typography.titleMedium,
//                        fontWeight = FontWeight.Bold,
//                        color = MaterialTheme.colorScheme.error
//                    )
//                    Text(
//                        text = "Više nemate pristup detaljima ovog sastanka.",
//                        style = MaterialTheme.typography.bodySmall,
//                        color = MaterialTheme.colorScheme.onSurfaceVariant
//                    )
//                }
//            }
//            return@Scaffold // Prekida iscrtavanje svega ostalog
//        }

        uiState.meeting?.let { details ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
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
                            uiState.interestName?.let {
                                StatusBadge(icon = getActivityIcon(it), text = it)
                            }
                            StatusBadge(icon = Icons.Default.Groups, text = details.groupType)
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            "ORGANIZATOR",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        AdminHeader(
                            admin = uiState.admin,
                            currentUserId = viewModel.currentUserId,
                            isBanned = viewModel.isAdminBanned,
                            isBlocked = blockedUserIds.contains(uiState.admin?.id),
                            isBlockedByHim = usersWhoBlockedMeIds.contains(uiState.admin?.id),
                            onAdminClick = onParticipantClick
                        )
                    }
                }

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
                        InfoRow(Icons.Default.CalendarToday, formatDate(details.date), "Datum")
                        InfoRow(Icons.Default.Schedule, "${formatTime(details.timeFrom)} – ${formatTime(details.timeTo)}", "Vreme")

                        val rawLocation = details.location
                        val isOnline = rawLocation != null && android.util.Patterns.WEB_URL.matcher(rawLocation).matches()
                        InfoRow(
                            icon = if (isOnline) Icons.Default.Link else Icons.Default.LocationOn,
                            value = rawLocation,
                            label = if (isOnline) "Link do sastanka" else "Lokacija",
                            isLink = isOnline
                        )

                        InfoRow(Icons.Default.Wc, details.gender, "Preferirani pol")
                        if (!uiState.subjectName.isNullOrBlank()) {
                            InfoRow(Icons.AutoMirrored.Filled.MenuBook, uiState.subjectName, "Predmet")
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Učesnici (${uiState.participants.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Maksimalno: ${details.participantCount}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (uiState.participants.isEmpty()) {
                            Text("Nema učesnika.", style = MaterialTheme.typography.bodyMedium)
                        } else {
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                maxItemsInEachRow = 3
                            ) {
                                uiState.participants.forEach { participant ->
                                    if (participant.userId != uiState.admin?.id) {
                                        FullParticipantCard(
                                            participant = participant,
                                            currentUserId = viewModel.currentUserId,
                                            isBlocked = uiState.blockedUserIds.contains(participant.userId),
                                            isBlockedByHim = uiState.usersWhoBlockedMeIds.contains(participant.userId),
                                            onClick = onParticipantClick,
                                            modifier = Modifier.width(90.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.leaveError?.contains("opozvan poziv", ignoreCase = true) == true) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Poziv je opozvan ili više nije validan.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )

                        }
                    } else {
                        when {
                            uiState.canEdit -> PrimaryActionButton(
                                "Uredi sastanak",
                                icon = Icons.Default.Edit
                            ) {
                                onEditClick(details.id)
                            }

                            uiState.isFinished -> Text(
                                "Sastanak je završen",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            uiState.isMember -> {
                                PrimaryActionButton(
                                    text = if (isLeaving) "Napuštanje..." else "Napusti sastanak",
                                    isDanger = true,
                                    icon = if (isLeaving) null else Icons.AutoMirrored.Filled.ExitToApp,
                                    enabled = !isLeaving,
                                    onClick = {
                                        isLeaving = true
                                        val isPrivate =
                                            details.type.contains("Privatni", ignoreCase = true)

                                        viewModel.leaveMeeting(
                                            meetingId = details.id,
                                            userId = viewModel.currentUserId,
                                            onSuccess = {
                                                isLeaving = false
                                                if (isPrivate) {
                                                    navController.navigate(AppDestinations.HOME_ROUTE) {
                                                        popUpTo(AppDestinations.HOME_ROUTE) {
                                                            inclusive = true
                                                        }
                                                    }
                                                } else {
                                                    viewModel.loadMeetingDetails()
                                                    viewModel.clearLeaveError()
                                                    //uiState.leaveError = null
                                                }
                                            },
                                            onError = { error ->
                                                isLeaving = false
                                                //uiState.leaveError = error
                                                viewModel.clearLeaveError()
                                            }
                                        )
                                    }
                                )
                            }

                            else -> {
                                val isPrivate =
                                    details.type.equals("Privatni sastanak", ignoreCase = true)

                                if (fromNotification && isPrivate) {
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
                                                )
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = MaterialTheme.colorScheme.error
                                            ),
                                            border = BorderStroke(
                                                1.dp,
                                                MaterialTheme.colorScheme.error
                                            )
                                        ) { Text("Odbij") }

                                        Button(
                                            onClick = {
                                                isJoining = true
                                                //uiState.leaveError = null
                                                viewModel.clearLeaveError()
                                                viewModel.acceptInvitation(
                                                    meetingId = details.id,
                                                    notificationId = notificationId,
                                                    onSuccess = {
                                                        isJoining = false
                                                        viewModel.loadMeetingDetails()
                                                    },
//                                                    onError = { isJoining = false;
////                                                        leaveError = it
//
//                                                    }
                                                    onError = { poruka ->
                                                        isJoining = false
                                                        // OVDE POZIVAŠ VIEWMODEL
                                                        viewModel.setLeaveError(poruka)
                                                    }
                                                )
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                            shape = RoundedCornerShape(8.dp),
                                            enabled = !isJoining
                                        ) {
                                            if (isJoining) CircularProgressIndicator(
                                                color = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            else Text("Prihvati")
                                        }
                                    }
                                } else {
                                    val isFull = (uiState.meeting?.participantCount
                                        ?: 0) <= uiState.participants.size
                                    PrimaryActionButton(
                                        text = if (isFull) "Sastanak popunjen" else "Prijavi se na sastanak",
                                        enabled = !isFull && !isJoining,
                                        icon = Icons.Default.CheckCircle
                                    ) {
                                        isJoining = true
                                        viewModel.joinMeeting(
                                            onSuccess = {
                                                isJoining = false
                                                if (notificationId != -1) {
                                                    viewModel.rejectInvitation(
                                                        meetingId = details.id,
                                                        notificationId = notificationId,
                                                        onSuccess = { }
                                                    )
                                                }
                                                viewModel.loadMeetingDetails()
                                            },
//                                            onError = { isJoining = false; leaveError = it }
                                            onError = { poruka ->
                                                isJoining = false
                                                // OVDE POZIVAŠ VIEWMODEL
                                                viewModel.setLeaveError(poruka)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

//                    leaveError?.let { error ->
//                        Text(
//                            text = error,
//                            color = MaterialTheme.colorScheme.error,
//                            style = MaterialTheme.typography.bodySmall,
//                            modifier = Modifier.padding(top = 8.dp)
//                        )
//                    }
                    uiState.leaveError?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        } ?: Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text("Nema dostupnih detalja o sastanku.")
        }
    }
}

@Composable
fun AdminHeader(
    admin: UserProfile?,
    currentUserId: Int,
    isBanned: Boolean,
    isBlocked: Boolean,
    isBlockedByHim: Boolean,
    onAdminClick: (Int) -> Unit
) {
    val isAnyBlocked = isBlocked || isBlockedByHim
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(enabled = admin?.id != currentUserId && !isAnyBlocked) { admin?.let { onAdminClick(it.id) } }
    ) {
        if (isAnyBlocked) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Blokiran korisnik",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "Blokiran korisnik",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {

            AvatarWithStatus(imageUrl = admin?.imageUrl, status = admin?.status, size = 48.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${admin?.firstName.orEmpty()} ${admin?.lastName.orEmpty()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    admin?.universityName ?: "Univerzitet nije naveden",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        if (isBanned) {
            Text(
                text = "Banovan",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        Icon(
            Icons.Default.WorkspacePremium,
            "Admin",
            tint = Color(0xFFFFB300),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun InfoRow(
    icon: ImageVector,
    value: String?,
    label: String,
    isLink: Boolean = false
) {
    val context = LocalContext.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isLink && !value.isNullOrBlank()) {
                val intent = Intent(
                    Intent.ACTION_VIEW, Uri.parse(
                        if (value?.startsWith("http") == true) value else "https://$value"
                    )
                )
                context.startActivity(intent)
            }
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = value ?: "-",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = if (isLink) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (isLink) TextDecoration.Underline else TextDecoration.None
            )
        }
    }
}

@Composable
fun FullParticipantCard(
    participant: MeetingParticipantDto,
    currentUserId: Int,
    isBlocked: Boolean,
    isBlockedByHim: Boolean,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isAnyBlocked = isBlocked || isBlockedByHim
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable(enabled = !isAnyBlocked) {
                if (participant.userId != currentUserId && !isAnyBlocked) {
                    onClick(participant.userId)
                }
            }
    ) {
        if (isAnyBlocked) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Blokiran korisnik",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Blokiran",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "korisnik",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            AvatarWithStatus(
                imageUrl = participant.profileImageUrl,
                status = participant.status,
                size = 56.dp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = participant.firstName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                fontSize = 12.sp,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = participant.lastName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                fontSize = 11.sp,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PrimaryActionButton(
    text: String,
    isDanger: Boolean = false,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isDanger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
    ) {
        if (icon != null) { Icon(icon, null); Spacer(Modifier.width(8.dp)) }
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AvatarWithStatus(
    imageUrl: String?,
    status: String?,
    size: Dp = 56.dp
) {
    Box(modifier = Modifier.size(size)) {
        if (imageUrl.isNullOrBlank()) {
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
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(size * 0.6f)
                )
            }
        } else {
            AsyncImage(
                model = imageUrl,
                contentDescription = "User avatar",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }

        Box(
            modifier = Modifier
                .size(size * 0.25f)
                .clip(CircleShape)
                .background(statusToColor(status))
                .align(Alignment.BottomEnd)
                .offset(x = (-4).dp, y = (-4).dp)
        )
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

@Composable
fun StatusBadge(icon: ImageVector, text: String) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}