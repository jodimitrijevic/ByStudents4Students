package com.example.bystudents4students.ui.meeting_creation

import android.app.Activity
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.example.bystudents4students.ui.common.BottomBar
import com.example.bystudents4students.ui.common.TimePickerBox
import com.example.bystudents4students.ui.common.MeetingModeToggle
import com.example.bystudents4students.ui.common.DatePickerBox
import com.example.bystudents4students.ui.common.ParticipantCountStepper
import com.example.bystudents4students.ui.common.LocationAutocompleteField
import com.example.bystudents4students.ui.navigation.AppDestinations
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMeetingScreen(
    navController: NavHostController,
    viewModel: CreateMeetingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    val context = LocalContext.current
    var backPressedTime by remember { mutableLongStateOf(0L) }

    BackHandler {
        val currentTime = System.currentTimeMillis()
        if (currentTime - backPressedTime < 2000) {
            (context as? Activity)?.finish()
        } else {
            Toast.makeText(context, "Kliknite još jednom za izlaz", Toast.LENGTH_SHORT).show()
            backPressedTime = currentTime
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Kreiraj sastanak") }
            )
        },
        bottomBar = {
            BottomBar(navController = navController)
        }
    ){ innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ){
            Spacer(modifier = Modifier.height(12.dp))
            CreateMeetingContent(
                uiState = uiState,
                viewModel = viewModel,
                navController = navController
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMeetingContent(
    uiState: CreateMeetingUiState,
    viewModel: CreateMeetingViewModel,
    navController: NavController
) {
    var successMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    var timeError by rememberSaveable { mutableStateOf<String?>(null) }
    var dateError by rememberSaveable { mutableStateOf<String?>(null) }
    var linkError by rememberSaveable { mutableStateOf<String?>(null) }

    fun validateDateAndTime(
        timeFrom: String,
        timeTo: String,
        date: String
    ): Pair<String?, String?> {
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
            val now = java.time.LocalDateTime.now()
            val selectedDate = try {
                java.time.LocalDate.parse(date)
            } catch (e: Exception) {
                null
            }

            if (selectedDate != null && timeFrom.isNotBlank()) {
                try {
                    val selectedTime = java.time.LocalTime.parse(timeFrom)
                    val selectedDateTime = java.time.LocalDateTime.of(selectedDate, selectedTime)

                    if (selectedDateTime.isBefore(now)) {
                        timeErr = "Izabrano vreme je već prošlo"
                    }
                } catch (e: Exception) {
                }
            } else if (selectedDate != null && selectedDate.isBefore(java.time.LocalDate.now())) {
                dateErr = "Izabrani datum ne može biti u prošlosti"
            }
        }

        return Pair(timeErr, dateErr)
    }

    LaunchedEffect(Unit)
    {
        viewModel.resetForm()
    }

    LaunchedEffect(uiState.timeFrom, uiState.timeTo, uiState.date) {
        val (tError, dError) = validateDateAndTime(uiState.timeFrom, uiState.timeTo, uiState.date)
        timeError = tError
        dateError = dError
    }

    LaunchedEffect(uiState.location, uiState.isOnline) {
        linkError =
            if (uiState.isOnline &&
                uiState.location.isNotBlank() &&
                !viewModel.isValidUrl(uiState.location)
            ) {
                "Uneti link nije validan"
            } else null
    }

    val subjectRequired = uiState.selectedActivityType?.name in listOf("Učenje", "Projekat")

    val isFormValid =
        uiState.title.isNotBlank() &&
                uiState.selectedActivityType != null &&
                uiState.timeFrom.isNotBlank() &&
                uiState.timeTo.isNotBlank() &&
                uiState.date.isNotBlank() &&
                (!subjectRequired || uiState.selectedSubject != null && uiState.selectedAcademicInterest != null) &&
                timeError == null &&
                dateError == null &&
                linkError == null

    val displayType = uiState.selectedType.ifBlank { "" }
    val displayActivity = uiState.selectedActivityType?.name.orEmpty()
    val displayUniversity = uiState.selectedUniversity?.name.orEmpty()
    val displayFaculty = uiState.selectedFaculty?.name.orEmpty()
    val displayStudyLevel = uiState.selectedStudyLevel ?: ""
    val displayStudyProgram = uiState.selectedStudyProgram?.name.orEmpty()
    val displayStudyYear = uiState.selectedStudyYear?.toString() ?: ""
    val displaySubject = uiState.selectedSubject?.name.orEmpty()
    val displayGroupType = uiState.selectedGroupType.orEmpty()
    val displayGender = uiState.selectedGender.orEmpty()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        UnifiedCardSection(
            title = "Osnovne informacije",
            icon = Icons.Default.Info
        ) {
            OutlinedTextField(
                value = uiState.title,
                onValueChange = viewModel::setTitle,
                label = { Text("Naziv sastanka") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Odaberite naziv sastanka") }
            )

            UnifiedDropdownField(
                label = "Tip sastanka",
                options = uiState.typeOptions,
                selectedOption = displayType,
                onSelect = viewModel::setType
            )

            UnifiedDropdownField(
                label = "Tip aktivnosti",
                options = uiState.activityTypes.map { it.name },
                selectedOption = displayActivity,
                onSelect = {
                    viewModel.selectActivityType(
                        uiState.activityTypes.find { a -> a.name == it }
                    )
                }
            )
        }

        if (subjectRequired) {
            UnifiedCardSection(
                title = "Detalji o predmetu",
                icon = Icons.Default.School
            ) {
                Text(
                    text = "Izaberite podatke redom kako bi se filtrirali dostupni predmeti.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                UnifiedDropdownField(
                    label = "Univerzitet",
                    options = uiState.universities.map { it.name },
                    selectedOption = displayUniversity,
                    enabled = !uiState.isLoadingUniversities,
                    isLoading = uiState.isLoadingUniversities,
                    onSelect = {
                        viewModel.selectUniversity(
                            uiState.universities.find { u -> u.name == it }
                        )
                    }
                )

                UnifiedDropdownField(
                    label = "Fakultet",
                    options = uiState.faculties.map { it.name },
                    selectedOption = displayFaculty,
                    enabled = uiState.selectedUniversity != null && !uiState.isLoadingFaculties,
                    isLoading = uiState.isLoadingFaculties,
                    onSelect = {
                        viewModel.selectFaculty(
                            uiState.faculties.find { f -> f.name == it }
                        )
                    }
                )

                UnifiedDropdownField(
                    label = "Nivo studija",
                    options = uiState.studyLevels,
                    selectedOption = displayStudyLevel,
                    enabled = uiState.selectedFaculty != null,
                    onSelect = viewModel::selectStudyLevel
                )

                UnifiedDropdownField(
                    label = "Studijski program",
                    options = uiState.studyPrograms.map { it.name },
                    selectedOption = displayStudyProgram,
                    enabled = uiState.selectedStudyLevel != null && !uiState.isLoadingPrograms,
                    isLoading = uiState.isLoadingPrograms,
                    onSelect = {
                        viewModel.selectStudyProgram(
                            uiState.studyPrograms.find { p -> p.name == it }
                        )
                    }
                )

                UnifiedDropdownField(
                    label = "Godina studija",
                    options = uiState.studyYears.map { it.toString() },
                    selectedOption = displayStudyYear,
                    enabled = uiState.selectedStudyProgram != null && !uiState.isLoadingYears,
                    isLoading = uiState.isLoadingYears,
                    onSelect = { it.toIntOrNull()?.let(viewModel::selectStudyYear) }
                )

                UnifiedDropdownField(
                    label = "Predmet",
                    options = uiState.subjects.map { it.name },
                    selectedOption = displaySubject,
                    enabled = uiState.selectedStudyYear != null && !uiState.isLoadingSubjects,
                    isLoading = uiState.isLoadingSubjects,
                    onSelect = {
                        viewModel.selectSubject(
                            uiState.subjects.find { s -> s.name == it }
                        )
                    }
                )
                val displayAcademicInterest = uiState.selectedAcademicInterest?.name.orEmpty()

                UnifiedDropdownField(
                    label = "Uža oblast interesovanja",
                    options = uiState.academicInterests.map { it.name },
                    selectedOption = displayAcademicInterest,
                    enabled = uiState.selectedSubject != null && !uiState.isLoadingAcademicInterests,
                    isLoading = uiState.isLoadingAcademicInterests,
                    onSelect = { name ->
                        viewModel.selectAcademicInterest(
                            uiState.academicInterests.find { it.name == name }
                        )
                    }
                )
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

            Spacer(modifier = Modifier.height(8.dp))

            val isLocationValid by viewModel.isLocationValid.collectAsState()

            if (uiState.isOnline) {
                OutlinedTextField(
                    value = uiState.location,
                    onValueChange = viewModel::setLocation,
                    label = { Text("Unesite link za onlajn sastanak") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = !isLocationValid,
                    placeholder = { Text("Odaberite link za onlajn sastanak") },
                    shape = RoundedCornerShape(12.dp)
                )
                if (!isLocationValid && uiState.location.isNotBlank()) {
                    Text(
                        text = "Uneti link nije validan",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }
            } else {
                LocationAutocompleteField(
                    value = uiState.location,
                    onValueChange = viewModel::setLocation,
                    label = "Lokacija sastanka",
                    placeholder = "Unesite adresu",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        UnifiedCardSection(
            title = "Grupa",
            icon = Icons.Default.Group
        ) {
            Text(
                text = "Tip grupe",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            GroupTypeSelector(
                selectedGroupType = uiState.selectedGroupType,
                onGroupTypeSelected = viewModel::selectGroupType
            )

            if (uiState.selectedGroupType == "Mala grupa" || uiState.selectedGroupType == "Velika grupa") {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Broj učesnika",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                ParticipantCountStepper(
                    count = uiState.participantCount,
                    groupType = uiState.selectedGroupType,
                    onCountChange = viewModel::setParticipantCount
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Preferirani pol",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            GenderSelector(
                selectedGender = uiState.selectedGender,
                onGenderSelected = viewModel::selectGender
            )
        }

        UnifiedCardSection(
            title = "Vreme sastanka",
            icon = Icons.Default.Schedule
        ) {
            DatePickerBox(
                label = "Datum sastanka",
                date = uiState.date,
                onDateSelected = viewModel::setDate,
                placeholderText = "Odaberite datum"
            )
            if (dateError != null) {
                Text(
                    text = dateError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    TimePickerBox(
                        label = "Vreme od",
                        time = uiState.timeFrom,
                        onTimeSelected = viewModel::setTimeFrom,
                        placeholderText = "Odaberite vreme od"
                    )
                    if (timeError != null) {
                        Text(
                            text = timeError ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    TimePickerBox(
                        label = "Vreme do",
                        time = uiState.timeTo,
                        onTimeSelected = viewModel::setTimeTo,
                        placeholderText = "Odaberite vreme do"
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    if (errorMessage != null) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp)
            )
        }
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = {
                errorMessage = null
                successMessage = null
                if (isFormValid) {
                    viewModel.createMeeting(
                        onSuccess = { meetingId ->
                            val activityTypeId = uiState.selectedActivityType?.id ?: 0
                            val interestId = uiState.selectedAcademicInterest?.id ?: 0

                            val genderParam = if (uiState.selectedGender.isBlank())
                                "Nije bitno"
                            else
                                uiState.selectedGender

                            val maxParticipants = uiState.participantCount

                            navController.navigate(
                                AppDestinations.recommendUsersRouteWithArgs(
                                    meetingId = meetingId,
                                    activityTypeId = activityTypeId,
                                    interestId = interestId,
                                    gender = genderParam,
                                    maxParticipants = maxParticipants
                                )
                            ) {
                                popUpTo(AppDestinations.CREATE_MEETING_ROUTE) { inclusive = true }
                            }
                        },
                        onError = { error ->
                            errorMessage = error
                        }
                    )
                } else {
                    errorMessage = "Molimo popunite sva obavezna polja ispravno."
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                disabledContainerColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .padding(horizontal = 48.dp)
                .height(48.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Kreiraj sastanak",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
fun UnifiedCardSection(
    title: String,
    icon: ImageVector,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedDropdownField(
    label: String,
    options: List<String>,
    selectedOption: String,
    onSelect: (String) -> Unit,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }

    val displayText = if (selectedOption.isNotBlank()) selectedOption else "Odaberite $label"

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        OutlinedTextField(
            value = displayText,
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
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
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
                    }
                )
            }
        }
    }
}

@Composable
fun GenderSelector(
    selectedGender: String?,
    onGenderSelected: (String) -> Unit
) {
    val options = listOf("Muško", "Žensko", "Nije bitno")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                RoundedCornerShape(14.dp)
            )
            .padding(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = selectedGender == option

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected)
                            MaterialTheme.colorScheme.primary
                        else Color.Transparent
                    )
                    .clickable { onGenderSelected(option) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    color = if (isSelected)
                        MaterialTheme.colorScheme.onPrimary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
@Composable
fun GroupTypeSelector(
    selectedGroupType: String?,
    onGroupTypeSelected: (String) -> Unit
) {
    val options = listOf("1-na-1", "Mala grupa", "Velika grupa")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                RoundedCornerShape(14.dp)
            )
            .padding(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = selectedGroupType == option

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected)
                            MaterialTheme.colorScheme.primary
                        else Color.Transparent
                    )
                    .clickable { onGroupTypeSelected(option) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    color = if (isSelected)
                        MaterialTheme.colorScheme.onPrimary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}