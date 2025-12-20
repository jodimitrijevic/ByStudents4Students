package com.example.bystudents4students.ui.meeting_creation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Remove
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.Instant
import java.time.ZoneId
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material.icons.filled.Info

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMeetingScreen(
    viewModel: CreateMeetingViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Kreiraj sastanak",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CreateMeetingContent(uiState, viewModel)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMeetingContent(
    uiState: CreateMeetingUiState,
    viewModel: CreateMeetingViewModel
) {
    var successMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    var timeError by rememberSaveable { mutableStateOf<String?>(null) }
    var dateError by rememberSaveable { mutableStateOf<String?>(null) }

    fun validateDateAndTime(timeFrom: String, timeTo: String, date: String): Pair<String?, String?> {
        var timeErr: String? = null
        var dateErr: String? = null

        if (timeFrom.isNotBlank() && timeTo.isNotBlank()) {
            val fromParts = timeFrom.split(":").mapNotNull { it.toIntOrNull() }
            val toParts = timeTo.split(":").mapNotNull { it.toIntOrNull() }
            if (fromParts.size == 2 && toParts.size == 2) {
                val fromMinutes = fromParts[0] * 60 + fromParts[1]
                val toMinutes = toParts[0] * 60 + toParts[1]
                if (fromMinutes >= toMinutes) {
                    timeErr = "Vreme OD mora biti pre vremena DO"
                }
            }
        }

        if (date.isNotBlank()) {
            val today = java.time.LocalDate.now()
            val selectedDate = try {
                java.time.LocalDate.parse(date)
            } catch (e: Exception) {
                null
            }
            if (selectedDate != null && selectedDate.isBefore(today)) {
                dateErr = "Izabrani datum ne može biti u prošlosti"
            }
        }

        return Pair(timeErr, dateErr)
    }

    LaunchedEffect(uiState.timeFrom, uiState.timeTo, uiState.date) {
        val (tError, dError) = validateDateAndTime(uiState.timeFrom, uiState.timeTo, uiState.date)
        timeError = tError
        dateError = dError
    }

    val subjectRequired =
        uiState.selectedActivityType?.name in listOf("Učenje", "Projekat")

    val isFormValid =
        uiState.title.isNotBlank() &&
                uiState.selectedActivityType != null &&
                uiState.timeFrom.isNotBlank() &&
                uiState.timeTo.isNotBlank() &&
                uiState.date.isNotBlank() &&
                (!subjectRequired || uiState.selectedSubject != null) &&
                timeError == null &&
                dateError == null

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        CardSection("Osnovne informacije") {

            OutlinedTextField(
                value = uiState.title,
                onValueChange = viewModel::setTitle,
                label = { Text("Naziv sastanka") },
                modifier = Modifier.fillMaxWidth()
            )

            DropdownField(
                label = "Tip sastanka",
                options = uiState.typeOptions,
                selectedOption = uiState.selectedType,
                onSelect = viewModel::setType
            )

            DropdownField(
                label = "Tip aktivnosti",
                options = uiState.activityTypes.map { it.name },
                selectedOption = uiState.selectedActivityType?.name ?: "",
                onSelect = {
                    viewModel.selectActivityType(
                        uiState.activityTypes.find { a -> a.name == it }
                    )
                }
            )
        }

        if (subjectRequired) {

            CardSection("Detalji o predmetu") {

                Text(
                    text = "Izaberite podatke redom kako bi se filtrirali dostupni predmeti.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                DropdownField(
                    label = "Univerzitet",
                    options = uiState.universities.map { it.name },
                    selectedOption = uiState.selectedUniversity?.name ?: "",
                    enabled = !uiState.isLoadingUniversities,
                    isLoading = uiState.isLoadingUniversities,
                    onSelect = {
                        viewModel.selectUniversity(
                            uiState.universities.find { u -> u.name == it }
                        )
                    }
                )

                DropdownField(
                    label = "Fakultet",
                    options = uiState.faculties.map { it.name },
                    selectedOption = uiState.selectedFaculty?.name ?: "",
                    enabled = uiState.selectedUniversity != null && !uiState.isLoadingFaculties,
                    isLoading = uiState.isLoadingFaculties,
                    onSelect = {
                        viewModel.selectFaculty(
                            uiState.faculties.find { f -> f.name == it }
                        )
                    }
                )

                DropdownField(
                    label = "Nivo studija",
                    options = uiState.studyLevels,
                    selectedOption = uiState.selectedStudyLevel ?: "",
                    enabled = uiState.selectedFaculty != null,
                    onSelect = viewModel::selectStudyLevel
                )

                DropdownField(
                    label = "Studijski program",
                    options = uiState.studyPrograms.map { it.name },
                    selectedOption = uiState.selectedStudyProgram?.name ?: "",
                    enabled = uiState.selectedStudyLevel != null && !uiState.isLoadingPrograms,
                    isLoading = uiState.isLoadingPrograms,
                    onSelect = {
                        viewModel.selectStudyProgram(
                            uiState.studyPrograms.find { p -> p.name == it }
                        )
                    }
                )

                DropdownField(
                    label = "Godina studija",
                    options = uiState.studyYears.map { it.toString() },
                    selectedOption = uiState.selectedStudyYear?.toString() ?: "",
                    enabled = uiState.selectedStudyProgram != null && !uiState.isLoadingYears,
                    isLoading = uiState.isLoadingYears,
                    onSelect = { it.toIntOrNull()?.let(viewModel::selectStudyYear) }
                )

                DropdownField(
                    label = "Predmet",
                    options = uiState.subjects.map { it.name },
                    selectedOption = uiState.selectedSubject?.name ?: "",
                    enabled = uiState.selectedStudyYear != null && !uiState.isLoadingSubjects,
                    isLoading = uiState.isLoadingSubjects,
                    onSelect = {
                        viewModel.selectSubject(
                            uiState.subjects.find { s -> s.name == it }
                        )
                    }
                )
            }
        }

        CardSection("Način sastanka") {

            DropdownField(
                label = "Način sastanka",
                options = listOf("Onlajn", "Uživo"),
                selectedOption = uiState.meetingMode ?: "",
                onSelect = viewModel::setMeetingMode
            )

            if (uiState.meetingMode == "Uživo") {
                OutlinedTextField(
                    value = uiState.location,
                    onValueChange = viewModel::setLocation,
                    label = { Text("Lokacija") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        CardSection("Grupa") {
            DropdownField(
                label = "Tip grupe",
                options = uiState.groupTypes,
                selectedOption = uiState.selectedGroupType ?: "",
                onSelect = viewModel::selectGroupType
            )

            if (uiState.selectedGroupType == "Mala grupa" || uiState.selectedGroupType == "Velika grupa") {
                Text("Broj učesnika")

                ParticipantCountStepper(
                    count = uiState.participantCount,
                    groupType = uiState.selectedGroupType,
                    onCountChange = viewModel::setParticipantCount
                )
            }

            DropdownField(
                label = "Preferirani pol",
                options = uiState.genderOptions,
                selectedOption = uiState.selectedGender,
                onSelect = viewModel::selectGender
            )
        }

        CardSection("Vreme sastanka") {

            TimePickerField("Vreme od", uiState.timeFrom, viewModel::setTimeFrom)
            TimePickerField("Vreme do", uiState.timeTo, viewModel::setTimeTo)

            AnimatedVisibility(
                visible = timeError != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = timeError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }

            DatePickerField(
                label = "Datum sastanka",
                date = uiState.date,
                onDateSelected = viewModel::setDate
            )

            AnimatedVisibility(
                visible = dateError != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = dateError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
        }

        Button(
            onClick = {
                errorMessage = null
                successMessage = null
                viewModel.createMeeting(
                    onSuccess = { successMessage = "Sastanak uspešno kreiran!" },
                    onError = { errorMessage = it }
                )
            },
            enabled = isFormValid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kreiraj sastanak")
        }

        AnimatedVisibility(
            visible = errorMessage != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Text(
                text = errorMessage ?: "",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        AnimatedVisibility(
            visible = successMessage != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Text(
                text = successMessage ?: "",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun CardSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                content()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(
    label: String,
    options: List<String>,
    selectedOption: String,
    onSelect: (String) -> Unit,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedOption.ifBlank { "Odaberite $label" },
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            trailingIcon = {
                if (isLoading)
                    CircularProgressIndicator(Modifier.size(18.dp))
                else
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded)
            },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            if (options.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("Nema dostupnih opcija") },
                    onClick = {},
                    enabled = false
                )
            } else {
                options.forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            onSelect(it)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerField(
    label: String,
    time: String,
    onTimeSelected: (String) -> Unit
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }

    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(6.dp))

        Surface(
            shape = MaterialTheme.shapes.medium,
            tonalElevation = 2.dp,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = if (time.isBlank()) "Izaberite vreme" else time,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (time.isBlank())
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else
                        MaterialTheme.colorScheme.onSurface
                )

                IconButton(onClick = { showPicker = true }) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = "Izaberi vreme",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    if (showPicker) {
        val timeState = rememberTimePickerState()

        Dialog(onDismissRequest = { showPicker = false }) {
            Surface(
                shape = MaterialTheme.shapes.large,
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TimePicker(state = timeState)

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showPicker = false }) {
                            Text("Poništi")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = {
                            val formatted =
                                "%02d:%02d".format(timeState.hour, timeState.minute)
                            onTimeSelected(formatted)
                            showPicker = false
                        }) {
                            Text("OK")
                        }
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String,
    date: String,
    onDateSelected: (String) -> Unit
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }

    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(6.dp))

        Surface(
            shape = MaterialTheme.shapes.medium,
            tonalElevation = 2.dp,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = if (date.isBlank()) "Izaberite datum" else date,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (date.isBlank())
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else
                        MaterialTheme.colorScheme.onSurface
                )

                IconButton(onClick = { showPicker = true }) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Izaberi datum",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    if (showPicker) {
        val dateState = rememberDatePickerState()

        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let {
                        val selectedDate = Instant.ofEpochMilli(it)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                        onDateSelected(selectedDate.toString())
                    }
                    showPicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Poništi")
                }
            }
        ) {
            DatePicker(state = dateState)
        }
    }
}

@Composable
fun ParticipantCountStepper(
    count: Int,
    groupType: String?,
    onCountChange: (Int) -> Unit
) {
    val (min, max) = when (groupType) {
        "Mala grupa" -> 2 to 5
        "Velika grupa" -> 6 to 50
        else -> 2 to 2
    }

    var showInfoDialog by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        IconButton(
            onClick = { if (count > min) onCountChange(count - 1) },
            enabled = count > min
        ) {
            Icon(Icons.Default.Remove, contentDescription = "Smanji broj učesnika")
        }

        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleMedium
        )

        IconButton(
            onClick = { if (count < max) onCountChange(count + 1) },
            enabled = count < max
        ) {
            Icon(Icons.Default.Add, contentDescription = "Povećaj broj učesnika")
        }

        IconButton(onClick = { showInfoDialog = true }) {
            Icon(
                Icons.Default.Info,
                contentDescription = "Informacije o veličini grupe",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text("Veličina grupe") },
            text = { Text("Minimalni broj učesnika: $min\nMaksimalni broj učesnika: $max") },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("U redu")
                }
            }
        )
    }
}