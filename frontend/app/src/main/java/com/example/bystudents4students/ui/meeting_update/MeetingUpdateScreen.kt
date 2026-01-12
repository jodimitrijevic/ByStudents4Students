package com.example.bystudents4students.ui.meeting_update

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import com.example.bystudents4students.data.model.MeetingParticipantDto
import com.example.bystudents4students.ui.common.BottomBar
import com.example.bystudents4students.ui.common.DatePickerBox
import com.example.bystudents4students.ui.common.MeetingModeToggle
import com.example.bystudents4students.ui.common.TimePickerBox
import com.example.bystudents4students.ui.common.ParticipantCountStepper
import com.example.bystudents4students.ui.meeting_creation.UnifiedCardSection
import com.example.bystudents4students.ui.navigation.AppDestinations

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditMeetingScreen(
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
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Izmena sastanka") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Nazad"
                        )
                    }
                }
            )
        },
        bottomBar = { BottomBar(navController = navController) }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            UnifiedCardSection(
                title = "Osnovni podaci",
                icon = Icons.Default.Info
            ) {
                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = viewModel::onTitleChange,
                    label = { Text("Naslov") },
                    isError = uiState.errors.containsKey("title"),
                    modifier = Modifier.fillMaxWidth()
                )

                uiState.errors["title"]?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = uiState.activityTypeName,
                    onValueChange = {},
                    label = { Text("Tip aktivnosti") },
                    readOnly = true,
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState.subjectName.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = uiState.subjectName,
                        onValueChange = {},
                        label = { Text("Predmet") },
                        readOnly = true,
                        enabled = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            UnifiedCardSection(
                title = "Vreme i datum",
                icon = Icons.Default.Schedule
            ) {
                DatePickerBox(
                    label = "Datum",
                    date = uiState.date,
                    onDateSelected = viewModel::onDateChange,
                    placeholderText = "Odaberite datum"
                )

                uiState.errors["date"]?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                Spacer(Modifier.height(8.dp))

                TimePickerBox(
                    label = "Vreme od",
                    time = viewModel.getFormattedTimeForDisplay(uiState.timeFrom),
                    onTimeSelected = viewModel::onTimeFromChange,
                    placeholderText = "Odaberite vreme od"
                )

                uiState.errors["timeFrom"]?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                Spacer(Modifier.height(8.dp))

                TimePickerBox(
                    label = "Vreme do",
                    time = viewModel.getFormattedTimeForDisplay(uiState.timeTo),
                    onTimeSelected = viewModel::onTimeToChange,
                    placeholderText = "Odaberite vreme do"
                )

                uiState.errors["timeTo"]?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }

            UnifiedCardSection(
                title = "Način sastanka",
                icon = Icons.Default.Public
            ) {
                MeetingModeToggle(
                    isOnline = uiState.isOnline,
                    onModeChange = viewModel::setIsOnline
                )

                Spacer(Modifier.height(8.dp))

                val isLocationValid by viewModel.isLocationValid.collectAsState()

                OutlinedTextField(
                    value = uiState.location.orEmpty(),
                    onValueChange = viewModel::setLocation,
                    label = {
                        Text(
                            if (uiState.isOnline)
                                "Link za onlajn sastanak"
                            else
                                "Lokacija sastanka"
                        )
                    },
                    isError = uiState.isOnline && !isLocationValid,
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState.isOnline && !isLocationValid) {
                    Text(
                        "Uneti link nije validan",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            UnifiedCardSection(
                title = "Detalji sastanka",
                icon = Icons.Default.Settings
            ) {
                DropdownSelector(
                    label = "Tip sastanka",
                    selectedValue = uiState.type,
                    options = listOf("Privatni sastanak", "Javni sastanak"),
                    onValueSelected = viewModel::onTypeChange
                )

                Spacer(Modifier.height(8.dp))

                DropdownSelector(
                    label = "Tip grupe",
                    selectedValue = uiState.groupType,
                    options = listOf("1-na-1", "Mala grupa", "Velika grupa"),
                    onValueSelected = viewModel::onGroupTypeChange
                )

                Spacer(Modifier.height(8.dp))

                if (uiState.groupType == "1-na-1") {
                    Text("Broj učesnika: 2")
                } else {
                    ParticipantCountStepper(
                        count = uiState.participantCount,
                        groupType = uiState.groupType,
                        onCountChange = viewModel::onParticipantCountChange
                    )
                }

                Spacer(Modifier.height(8.dp))

                DropdownSelector(
                    label = "Pol",
                    selectedValue = uiState.gender,
                    options = listOf("Muški", "Ženski", "Neodređeno"),
                    onValueSelected = viewModel::onGenderChange
                )
            }

            UnifiedCardSection(
                title = "Učesnici",
                icon = Icons.Default.Group
            ) {
                if (uiState.isParticipantsLoading) {
                    CircularProgressIndicator()
                } else if (uiState.participants.isEmpty()) {
                    Text("Nema učesnika")
                } else {
                    uiState.participants.forEach {
                        ParticipantRow(
                            participant = it,
                            isAdmin = it.userId == uiState.adminUserId,
                            onRemoveClick = {
                                viewModel.removeParticipant(meetingId, it.userId)
                            }
                        )
                    }
                }
            }


            UnifiedCardSection(
                title = "Zahtevi za učestvovanje",
                icon = Icons.Default.MarkEmailUnread
            ) {
                if (uiState.isRequestsLoading) {
                    CircularProgressIndicator()
                } else if (uiState.requests.isEmpty()) {
                    Text("Nema zahteva")
                } else {
                    uiState.requests.forEach {
                        ParticipantRow(
                            participant = it,
                            onRemoveClick = {
                                viewModel.removeRequest(meetingId, it.userId)
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    viewModel.updateMeeting(
                        onSuccess = {
                            val detailsRoute = AppDestinations.activeMeetingDetailsRouteWithArg(meetingId)

                            navController.navigate(detailsRoute) {
                                popUpTo(AppDestinations.ACTIVE_MEETING_DETAILS_ROUTE) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }
                    )
                },
                enabled = !uiState.isLoading && uiState.errors.isEmpty(),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ){
                if (uiState.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
                } else {
                    Text("Sačuvaj promene")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelector(
    label: String,
    selectedValue: String,
    options: List<String>,
    onValueSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            label = { Text(label) },
            readOnly = true,
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            trailingIcon = {
                IconButton(
                    onClick = { expanded = !expanded }
                ) {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                }
            }
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onValueSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun ParticipantRow(
    participant: MeetingParticipantDto,
    isAdmin: Boolean = false,
    onRemoveClick: () -> Unit
) {
    val profileImageUrl = remember(participant.profileImageUrl) {
        participant.profileImageUrl.takeIf { !it.isNullOrBlank() }
    }

    val painter = rememberAsyncImagePainter(model = profileImageUrl)

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(12.dp)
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

            Column(
                modifier = Modifier.weight(1f)
            ) {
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

            if (!isAdmin) {
                IconButton(
                    onClick = onRemoveClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Ukloni učesnika",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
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