package com.example.bystudents4students.ui.meeting_creation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        CardSection(title = "Osnovne informacije") {

            OutlinedTextField(
                value = uiState.title,
                onValueChange = viewModel::setTitle,
                label = { Text("Naziv sastanka") },
                modifier = Modifier.fillMaxWidth()
            )

            DropdownField(
                label = "Tip sastanka",
                options = uiState.typeOptions,
                selectedOption = uiState.selectedType ?: "",
                onSelect = viewModel::setType
            )

            DropdownField(
                label = "Tip aktivnosti",
                options = uiState.activityTypes.map { it.name },
                selectedOption = uiState.selectedActivityType?.name ?: "",
                onSelect = { name ->
                    val selected = uiState.activityTypes.find { it.name == name }
                    viewModel.selectActivityType(selected)
                }
            )

            if (uiState.selectedActivityType?.name in listOf("Učenje", "Projekat")) {
                CardSection(title = "Detalji o predmetu") {

                    DropdownField(
                        label = "Univerzitet",
                        options = uiState.universities.map { it.name },
                        selectedOption = uiState.selectedUniversity?.name ?: "",
                        onSelect = { name ->
                            val uni = uiState.universities.find { it.name == name }
                            viewModel.selectUniversity(uni)
                        }
                    )

                    DropdownField(
                        label = "Fakultet",
                        options = uiState.faculties.map { it.name },
                        selectedOption = uiState.selectedFaculty?.name ?: "",
                        onSelect = { name ->
                            val faculty = uiState.faculties.find { it.name == name }
                            viewModel.selectFaculty(faculty)
                        }
                    )

                    DropdownField(
                        label = "Nivo studija",
                        options = uiState.studyLevels,
                        selectedOption = uiState.selectedStudyLevel ?: "",
                        onSelect = { level ->
                            viewModel.selectStudyLevel(level)
                        }
                    )

                    DropdownField(
                        label = "Studijski program",
                        options = uiState.studyPrograms.map { it.name },
                        selectedOption = uiState.selectedStudyProgram?.name ?: "",
                        onSelect = { name ->
                            val program = uiState.studyPrograms.find { it.name == name }
                            viewModel.selectStudyProgram(program)
                        }
                    )

                    if (uiState.studyYears.isNotEmpty()) {
                        DropdownField(
                            label = "Godina studija",
                            options = uiState.studyYears.map { it.toString() },
                            selectedOption = uiState.selectedStudyYear?.toString() ?: "",
                            onSelect = { yearString ->
                                yearString.toIntOrNull()?.let { year ->
                                    viewModel.selectStudyYear(year)
                                }
                            }
                        )
                    } else {
                        Text(text = "Nema dostupnih godina")
                    }

                    DropdownField(
                        label = "Predmet",
                        options = uiState.subjects.map { it.name },
                        selectedOption = uiState.selectedSubject?.name ?: "",
                        onSelect = { name ->
                            val subject = uiState.subjects.find { it.name == name }
                            viewModel.selectSubject(subject)
                        }
                    )
                }
            }
        }

        CardSection(title = "Način sastanka") {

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

        CardSection(title = "Grupa") {
            DropdownField(
                label = "Tip grupe",
                options = uiState.groupTypes,
                selectedOption = uiState.selectedGroupType ?: "",
                onSelect = viewModel::selectGroupType
            )

            if (uiState.selectedGroupType != "1-na-1") {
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

        CardSection(title = "Vreme sastanka") {
            TimePickerField(
                label = "Vreme od",
                time = uiState.timeFrom,
                onTimeSelected = viewModel::setTimeFrom
            )

            TimePickerField(
                label = "Vreme do",
                time = uiState.timeTo,
                onTimeSelected = viewModel::setTimeTo
            )

            DatePickerField(
                label = "Datum sastanka",
                date = uiState.date,
                onDateSelected = viewModel::setDate
            )
        }

        val isFormValid =
            uiState.title.isNotBlank() &&
                    uiState.selectedActivityType != null &&
                    uiState.timeFrom.isNotBlank() &&
                    uiState.timeTo.isNotBlank() &&
                    uiState.date.isNotBlank()

        Button(
            onClick = {
                errorMessage = null
                successMessage = null

                viewModel.createMeeting(
                    onSuccess = {
                        successMessage = "Sastanak uspešno kreiran!"
                    },
                    onError = { error ->
                        errorMessage = error
                    }
                )
            },
            enabled = isFormValid
        ) {
            Text("Kreiraj sastanak")
        }

        errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        successMessage?.let {
            Text(
                text = it,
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
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val displayText = if (selectedOption.isNotBlank()) selectedOption else "Odaberite $label"

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.padding(vertical = 8.dp)
    ) {
        OutlinedTextField(
            value = displayText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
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

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        OutlinedTextField(
            value = time,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.outline,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            Icons.Default.AccessTime,
            contentDescription = "Pick time",
            modifier = Modifier
                .size(48.dp)
                .clickable { showPicker = true }
                .padding(12.dp),
            tint = MaterialTheme.colorScheme.primary
        )
    }

    if (showPicker) {
        val timeState = rememberTimePickerState()

        Dialog(onDismissRequest = { showPicker = false }) {
            Surface(shape = MaterialTheme.shapes.medium) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TimeInput(state = timeState)

                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showPicker = false }) { Text("Poništi") }
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(
                            onClick = {
                                val formatted = "%02d:%02d".format(timeState.hour, timeState.minute)
                                onTimeSelected(formatted)
                                showPicker = false
                            }
                        ) {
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

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = date,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.outline,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.Default.DateRange,
            contentDescription = "Pick date",
            modifier = Modifier
                .size(48.dp)
                .clickable { showPicker = true }
                .padding(12.dp),
            tint = MaterialTheme.colorScheme.primary
        )
    }

    if (showPicker) {
        val dateState = rememberDatePickerState()

        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedDateMillis = dateState.selectedDateMillis
                        if (selectedDateMillis != null) {
                            val selectedDate = Instant.ofEpochMilli(selectedDateMillis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                            onDateSelected(selectedDate.toString())
                        }
                        showPicker = false
                    }
                ) {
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

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        IconButton(
            onClick = {
                if (count > min) onCountChange(count - 1)
            }
        ) {
            Icon(Icons.Default.Remove, contentDescription = null)
        }

        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleMedium
        )

        IconButton(
            onClick = {
                if (count < max) onCountChange(count + 1)
            }
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
        }
    }
}