package com.example.bystudents4students.ui.meeting_update

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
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
import com.example.bystudents4students.ui.common.LocationAutocompleteField
import com.example.bystudents4students.ui.common.MeetingModeToggle
import com.example.bystudents4students.ui.common.TimePickerBox
import com.example.bystudents4students.ui.common.ParticipantCountStepper
import com.example.bystudents4students.ui.meeting_creation.GenderSelector
import com.example.bystudents4students.ui.meeting_creation.GroupTypeSelector
import com.example.bystudents4students.ui.meeting_creation.UnifiedCardSection
import com.example.bystudents4students.ui.my_profile.ReadOnlyField
import com.example.bystudents4students.ui.navigation.AppDestinations.manageParticipantsRouteWithArg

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
                title = { Text("Izmena sastanka", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Nazad")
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
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            UnifiedCardSection(title = "Osnovni podaci", icon = Icons.Default.Info) {
                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = viewModel::onTitleChange,
                    label = { Text("Naslov") },
                    isError = uiState.errors.containsKey("title"),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                uiState.errors["title"]?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(Modifier.height(12.dp))

                ReadOnlyField(label = "Tip aktivnosti", value = uiState.activityTypeName)

                if (uiState.subjectName.isNotEmpty()) {
                    ReadOnlyField(label = "Predmet", value = uiState.subjectName)
                }
            }

            UnifiedCardSection(title = "Vreme i datum", icon = Icons.Default.Schedule) {
                DatePickerBox(
                    label = "Datum",
                    date = uiState.date,
                    onDateSelected = viewModel::onDateChange,
                    placeholderText = "Odaberite datum"
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        TimePickerBox(
                            label = "Vreme od",
                            time = viewModel.getFormattedTimeForDisplay(uiState.timeFrom),
                            onTimeSelected = viewModel::onTimeFromChange,
                            placeholderText = "00:00"
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        TimePickerBox(
                            label = "Vreme do",
                            time = viewModel.getFormattedTimeForDisplay(uiState.timeTo),
                            onTimeSelected = viewModel::onTimeToChange,
                            placeholderText = "00:00"
                        )
                    }
                }
            }


            UnifiedCardSection(title = "Način sastanka", icon = Icons.Default.Public) {
                MeetingModeToggle(
                    isOnline = uiState.isOnline,
                    onModeChange = viewModel::setIsOnline
                )

                Spacer(Modifier.height(12.dp))

                val isLocationValid by viewModel.isLocationValid.collectAsState()

                if (uiState.isOnline) {
                    OutlinedTextField(
                        value = uiState.location.orEmpty(),
                        onValueChange = viewModel::setLocation,
                        label = { Text("Link za sastanak") },
                        isError = !isLocationValid,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    if (!isLocationValid && !uiState.location.isNullOrBlank()) {
                        Text(
                            text = "Uneti link nije validan",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                        )
                    }
                } else {
                    LocationAutocompleteField(
                        value = uiState.location.orEmpty(),
                        onValueChange = viewModel::setLocation,
                        label = "Lokacija sastanka",
                        placeholder = "Unesite adresu",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            UnifiedCardSection(title = "Detalji sastanka", icon = Icons.Default.Settings) {
                DropdownSelector(
                    label = "Tip sastanka",
                    selectedValue = uiState.type,
                    options = listOf("Privatni sastanak", "Javni sastanak"),
                    onValueSelected = viewModel::onTypeChange
                )

                Spacer(Modifier.height(12.dp))

                Text("Tip grupe", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                GroupTypeSelector(
                    selectedGroupType = uiState.groupType,
                    onGroupTypeSelected = viewModel::onGroupTypeChange
                )

                if (uiState.groupType != "1-na-1") {
                    Spacer(Modifier.height(12.dp))
                    ParticipantCountStepper(
                        count = uiState.participantCount,
                        groupType = uiState.groupType,
                        onCountChange = viewModel::onParticipantCountChange
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text("Preferirani pol", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                GenderSelector(
                    selectedGender = uiState.gender,
                    onGenderSelected = viewModel::onGenderChange
                )
            }

            UnifiedCardSection(title = "Učesnici i zahtevi", icon = Icons.Default.Group) {
                Card(
                    onClick = {
                        navController.navigate(manageParticipantsRouteWithArg(meetingId))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Upravljaj učesnicima sastanka",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${uiState.participants.size} učesnika · ${uiState.requests.size} zahteva",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForwardIos,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    viewModel.updateMeeting(
                        onSuccess = {
                            navController.popBackStack()
                        }
                    )
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Sačuvaj promene", fontWeight = FontWeight.Bold)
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
    val basePrimary = MaterialTheme.colorScheme.primary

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
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = basePrimary,
                unfocusedBorderColor = basePrimary.copy(alpha = 0.3f),
                focusedLabelColor = basePrimary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    },
                    onClick = {
                        onValueSelected(option)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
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