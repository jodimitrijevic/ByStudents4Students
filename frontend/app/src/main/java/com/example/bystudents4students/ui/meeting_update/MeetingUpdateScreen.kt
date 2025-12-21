package com.example.bystudents4students.ui.meeting_update

import androidx.compose.foundation.background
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

    uiState.errorMessage?.let {
        LaunchedEffect(it) {
            println("ERROR: $it")
            viewModel.clearMessages()
        }
    }
    uiState.successMessage?.let {
        LaunchedEffect(it) {
            println("SUCCESS: $it")
            viewModel.clearMessages()
        }
    }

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
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .background(Color(0xFFF5F5F5))
                    .verticalScroll(scrollState)
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Osnovni Podaci", style = MaterialTheme.typography.titleMedium)

                        Spacer(modifier = Modifier.height(12.dp))

                        EditableTextField(
                            label = "Naslov",
                            value = uiState.title,
                            onValueChange = viewModel::onTitleChange
                        )

                        EditableTextField(
                            label = "Datum (YYYY-MM-DD)",
                            value = uiState.date,
                            onValueChange = viewModel::onDateChange
                        )

                        EditableTextField(
                            label = "Vreme od (HH:mm)",
                            value = uiState.timeFrom,
                            onValueChange = viewModel::onTimeFromChange
                        )

                        EditableTextField(
                            label = "Vreme do (HH:mm)",
                            value = uiState.timeTo,
                            onValueChange = viewModel::onTimeToChange
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Lokacija", style = MaterialTheme.typography.titleMedium)

                        Spacer(modifier = Modifier.height(12.dp))

                        if (!uiState.isOnline) {
                            EditableTextField(
                                label = "Lokacija",
                                value = uiState.location ?: "",
                                onValueChange = viewModel::onLocationChange
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = uiState.isOnline,
                                onCheckedChange = viewModel::onIsOnlineChange
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Online sastanak")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Detalji Sastanka", style = MaterialTheme.typography.titleMedium)

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Tip aktivnosti: ${uiState.activityTypeName}")

                        if (uiState.activityTypeName == "Učenje" || uiState.activityTypeName == "Projekat") {
                            Text("Predmet: ${uiState.subjectName}")
                        }

                        DropdownSelector(
                            label = "Tip sastanka",
                            selectedValue = uiState.type,
                            options = listOf("Privatni sastanak", "Javni sastanak"),
                            onValueSelected = viewModel::onTypeChange
                        )

                        DropdownSelector(
                            label = "Tip grupe",
                            selectedValue = uiState.groupType,
                            options = listOf("Velika grupa", "Mala grupa", "1-na-1"),
                            onValueSelected = viewModel::onGroupTypeChange
                        )

                        EditableTextField(
                            label = "Broj učesnika",
                            value = uiState.participantCount.toString(),
                            onValueChange = { value ->
                                val intVal = value.toIntOrNull() ?: uiState.participantCount
                                viewModel.onParticipantCountChange(intVal)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = viewModel::updateMeeting,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = !uiState.isLoading
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Sačuvaj promene")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun EditableTextField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.LightGray
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelector(label: String, selectedValue: String, options: List<String>, onValueSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selectedValue,
            onValueChange = { },
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { selectionOption ->
                DropdownMenuItem(
                    text = { Text(selectionOption) },
                    onClick = {
                        onValueSelected(selectionOption)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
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
            selected = true,
            onClick = { }
        )
    }
}