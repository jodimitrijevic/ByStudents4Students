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
import com.example.bystudents4students.ui.common.DatePickerField
import com.example.bystudents4students.ui.common.MeetingModeToggle
import com.example.bystudents4students.ui.common.TimePickerField
import com.example.bystudents4students.ui.common.ParticipantCountStepper
import com.example.bystudents4students.ui.meeting_creation.CardSection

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
                title = {
                    Text(
                        text = "Izmena sastanka",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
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
    )  { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {

            CardSection(title = "Osnovni podaci") {
                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = viewModel::onTitleChange,
                    label = { Text("Naslov") },
                    isError = uiState.errors.containsKey("title"),
                    modifier = Modifier.fillMaxWidth()
                )
                uiState.errors["title"]?.let { errorMsg ->
                    Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = uiState.activityTypeName,
                    onValueChange = {},
                    label = { Text("Tip aktivnosti") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    enabled = false
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (uiState.subjectName.isNotEmpty()) {
                    OutlinedTextField(
                        value = uiState.subjectName,
                        onValueChange = {},
                        label = { Text("Predmet") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        enabled = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            CardSection(title = "Vreme i Lokacija") {
                DatePickerField(
                    label = "Datum",
                    date = uiState.date,
                    onDateSelected = viewModel::onDateChange
                )
                uiState.errors["date"]?.let { errorMsg ->
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                TimePickerField(
                    label = "Vreme od",
                    time = viewModel.getFormattedTimeForDisplay(uiState.timeFrom),
                    onTimeSelected = viewModel::onTimeFromChange
                )
                uiState.errors["timeFrom"]?.let { errorMsg ->
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                TimePickerField(
                    label = "Vreme do",
                    time = viewModel.getFormattedTimeForDisplay(uiState.timeTo),
                    onTimeSelected = viewModel::onTimeToChange
                )
                uiState.errors["timeTo"]?.let { errorMsg ->
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

                Spacer(modifier = Modifier.height(8.dp))

            CardSection("Način sastanka") {
                MeetingModeToggle(
                    isOnline = uiState.isOnline,
                    onModeChange = viewModel::setIsOnline
                )

                Spacer(modifier = Modifier.height(8.dp))

                val isLocationValid by viewModel.isLocationValid.collectAsState()

                if (uiState.isOnline) {
                    OutlinedTextField(
                        value = uiState.location ?: "",
                        onValueChange = { newValue -> viewModel.setLocation(newValue) },
                        label = { Text("Unesite link za onlajn sastanak") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = !isLocationValid,
                        singleLine = true,
                    )
                    if (!isLocationValid) {
                        Text(
                            text = "Uneti link nije validan",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = uiState.location ?: "",
                        onValueChange = viewModel::setLocation,
                        label = { Text("Lokacija sastanka") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            CardSection(title = "Detalji sastanka") {
                DropdownSelector(
                    label = "Tip sastanka",
                    selectedValue = uiState.type,
                    options = listOf("Privatni sastanak", "Javni sastanak"),
                    onValueSelected = viewModel::onTypeChange
                )
                uiState.errors["type"]?.let { errorMsg ->
                    Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(8.dp))

                DropdownSelector(
                    label = "Tip grupe",
                    selectedValue = uiState.groupType,
                    options = listOf("1-na-1", "Mala grupa", "Velika grupa"),
                    onValueSelected = viewModel::onGroupTypeChange
                )
                uiState.errors["groupType"]?.let { errorMsg ->
                    Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (uiState.groupType == "1-na-1") {
                    Text("Broj učesnika: 2", style = MaterialTheme.typography.bodyLarge)
                } else {
                    ParticipantCountStepper(
                        count = uiState.participantCount,
                        groupType = uiState.groupType,
                        onCountChange = viewModel::onParticipantCountChange
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                DropdownSelector(
                    label = "Pol",
                    selectedValue = uiState.gender,
                    options = listOf("Muški", "Ženski", "Neodređeno"),
                    onValueSelected = viewModel::onGenderChange
                )
                uiState.errors["gender"]?.let { errorMsg ->
                    Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.errors.isNotEmpty()) {
                val combinedErrors = uiState.errors.values.joinToString(separator = "\n")
                Text(
                    text = combinedErrors,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            CardSection(title = "Učesnici") {
                if (uiState.isParticipantsLoading) {
                    CircularProgressIndicator()
                }

                uiState.participantError?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (uiState.participants.isEmpty()) {
                    Text(
                        text = "Nema učesnika",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    val adminUserId = uiState.adminUserId

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Column {
                            uiState.participants.forEachIndexed { index, participant ->
                                ParticipantRow(
                                    participant = participant,
                                    isAdmin = participant.userId == adminUserId,
                                    onRemoveClick = {
                                        viewModel.removeParticipant(
                                            meetingId = meetingId,
                                            userId = participant.userId
                                        )
                                    }
                                )
                                if (index < uiState.participants.lastIndex) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }
            }

            CardSection(title = "Zahtevi za učestvovanje") {
                if (uiState.isRequestsLoading) {
                    CircularProgressIndicator()
                }

                uiState.requestError?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (uiState.requests.isEmpty()) {
                    Text(
                        text = "Nema učesnika",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Column {
                            uiState.requests.forEachIndexed { index, request ->
                                ParticipantRow(
                                    participant = request,
                                    onRemoveClick = {
                                        viewModel.removeRequest(
                                            meetingId = meetingId,
                                            userId = request.userId
                                        )
                                    }
                                )
                                if (index < uiState.requests.lastIndex) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = viewModel::updateMeeting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !uiState.isLoading && uiState.errors.isEmpty()
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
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