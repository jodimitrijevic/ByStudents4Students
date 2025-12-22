package com.example.bystudents4students.ui.meeting_update

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bystudents4students.ui.common.DatePickerField
import com.example.bystudents4students.ui.common.TimePickerField
import com.example.bystudents4students.ui.common.ParticipantCountStepper

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditMeetingScreen(
    meetingId: Int = 4,
    viewModel: UpdateMeetingViewModel = hiltViewModel(),
) {
    LaunchedEffect(meetingId) {
        viewModel.loadMeeting(meetingId)
    }

    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Izmena Sastanka", style = MaterialTheme.typography.titleLarge) },
            )
        },
        bottomBar = {
            BottomNavigationBar()
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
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

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = uiState.activityTypeName,
                onValueChange = {},
                label = { Text("Tip aktivnosti") },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                enabled = false
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.subjectName.isNotEmpty()) {
                OutlinedTextField(
                    value = uiState.subjectName,
                    onValueChange = {},
                    label = { Text("Predmet") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    enabled = false
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            DatePickerField(
                label = "Datum",
                date = uiState.date,
                onDateSelected = viewModel::onDateChange
            )
            uiState.errors["date"]?.let { errorMsg ->
                Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(12.dp))

            TimePickerField(
                label = "Vreme od",
                time = viewModel.getFormattedTimeForDisplay(uiState.timeFrom),
                onTimeSelected = viewModel::onTimeFromChange
            )
            uiState.errors["timeFrom"]?.let { errorMsg ->
                Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(12.dp))

            TimePickerField(
                label = "Vreme do",
                time = viewModel.getFormattedTimeForDisplay(uiState.timeTo),
                onTimeSelected = viewModel::onTimeToChange
            )
            uiState.errors["timeTo"]?.let { errorMsg ->
                Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!uiState.isOnline) {
                OutlinedTextField(
                    value = uiState.location ?: "",
                    onValueChange = viewModel::onLocationChange,
                    label = { Text("Lokacija") },
                    isError = uiState.errors.containsKey("location"),
                    modifier = Modifier.fillMaxWidth()
                )
                uiState.errors["location"]?.let { errorMsg ->
                    Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = uiState.isOnline,
                    onCheckedChange = viewModel::onIsOnlineChange
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Online sastanak")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column {
                DropdownSelector(
                    label = "Tip sastanka",
                    selectedValue = uiState.type,
                    options = listOf("Privatni sastanak", "Javni sastanak"),
                    onValueSelected = viewModel::onTypeChange
                )
                uiState.errors["type"]?.let { errorMsg ->
                    Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column {
                DropdownSelector(
                    label = "Tip grupe",
                    selectedValue = uiState.groupType,
                    options = listOf("1-na-1", "Mala grupa", "Velika grupa"),
                    onValueSelected = viewModel::onGroupTypeChange
                )
                uiState.errors["groupType"]?.let { errorMsg ->
                    Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Participant count
            if (uiState.groupType == "1-na-1") {
                Text("Broj učesnika: 2", style = MaterialTheme.typography.bodyLarge)
            } else {
                ParticipantCountStepper(
                    count = uiState.participantCount,
                    groupType = uiState.groupType,
                    onCountChange = viewModel::onParticipantCountChange
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column {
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

            Spacer(modifier = Modifier.height(24.dp))

            if (uiState.errors.isNotEmpty()) {
                val combinedErrors = uiState.errors.values.joinToString(separator = "\n")
                Text(
                    text = combinedErrors,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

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
fun BottomNavigationBar() {
    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Početna") },
            selected = false,
            onClick = { }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Poruke") },
            label = { Text("Poruke") },
            selected = false,
            onClick = { }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.AddBox, contentDescription = "Kreiraj") },
            label = { Text("Kreiraj") },
            selected = false,
            onClick = { }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, contentDescription = "Profil") },
            label = { Text("Profil") },
            selected = false,
            onClick = { }
        )
    }
}