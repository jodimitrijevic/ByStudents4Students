package com.example.bystudents4students.ui.profile_creation

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bystudents4students.data.model.StudyProgram
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileCreationScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    userId: Int,
    facultyId: Int,
    universityId: Int,
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.loadData(facultyId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kreiraj Profil") },
                // dodaj navigaciju nazad
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    if (uiState.isFormValid) {
                        val request = viewModel.gatherProfileData()
                        viewModel.submitProfile(3, request) // Postavi pravi userId
                    } else {
                        // ovde bi trebalo prikazati Snackbar ili Toast
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .navigationBarsPadding(),
                enabled = uiState.isFormValid && !uiState.isLoading
            ) {
                Text(if (uiState.isLoading) "Čuvanje..." else "Sačuvaj i nastavi")
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            ProfileImagePicker()
            Spacer(modifier = Modifier.height(16.dp))
            Text("Otpremi profilnu sliku", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = uiState.firstName,
                onValueChange = viewModel::setFirstName,
                label = { Text("Ime") },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )

            OutlinedTextField(
                value = uiState.lastName,
                onValueChange = viewModel::setLastName,
                label = { Text("Prezime") },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )

            DropdownField(
                label = "Nivo studija",
                options = uiState.studyLevels,
                selectedOption = uiState.studyLevel,
                onSelect = { viewModel.setStudyLevel(it) }
            )

            ProgramDropdown(
                programs = viewModel.filteredPrograms,
                selectedId = uiState.selectedStudyProgramId,
                onSelect = { viewModel.setStudyProgram(it) }
            )

            DropdownField(
                label = "Godina studija",
                options = viewModel.filteredYearsOfStudy.map { it.toString() },
                selectedOption = if (uiState.yearOfStudy > 0) uiState.yearOfStudy.toString() else "",
                onSelect = { viewModel.setYearOfStudy(it.toIntOrNull() ?: 0) }
            )

            DropdownField(
                label = "Pol",
                options = uiState.genders,
                selectedOption = uiState.gender,
                onSelect = { viewModel.setGender(it) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            InterestsSelection(
                categories = uiState.interestCategories,
                selectedInterests = uiState.selectedInterestIds,
                onToggle = viewModel::toggleInterest
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (uiState.errorMessage != null) {
                Text(uiState.errorMessage!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 16.dp))
            }

            Spacer(modifier = Modifier.height(96.dp))
        }
    }
}

@Composable
fun ProfileImagePicker() {
    Box(
        modifier = Modifier
            .size(100.dp)
            .clip(CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
            .clickable { /* Pokreni logiku za odabir slike */ },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.AddAPhoto,
            contentDescription = "Upload Picture",
            modifier = Modifier.size(40.dp)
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
    val selectionText = if (selectedOption.isNotBlank()) selectedOption else "Odaberite $label"

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.padding(vertical = 8.dp)
    ) {
        OutlinedTextField(
            value = selectionText,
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
            options.forEach { selectionOption ->
                DropdownMenuItem(
                    text = { Text(selectionOption) },
                    onClick = {
                        onSelect(selectionOption)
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
fun ProgramDropdown(
    programs: List<StudyProgram>,
    selectedId: Int,
    onSelect: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = programs.find { it.id == selectedId }?.name ?: "Odaberite studijski program"

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
    ) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Studijski program") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            programs.forEach { program ->
                DropdownMenuItem(
                    text = { Text(program.name) },
                    onClick = {
                        onSelect(program.id)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

@Composable
fun InterestsSelection(
    categories: List<com.example.bystudents4students.data.model.InterestCategory>,
    selectedInterests: Set<Int>,
    onToggle: (Int) -> Unit
) {
    if (categories.isEmpty()) {
        if (categories.isEmpty()) return
    }

    Text(
        "Interesovanja",
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 8.dp)
    )

    categories.forEach { category ->
        Text(
            category.name,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp).fillMaxWidth()
        )

        Column {
            category.interests.forEach { interest ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(interest.id) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = selectedInterests.contains(interest.id),
                        onCheckedChange = { onToggle(interest.id) }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(interest.name)
                }
            }
        }
    }
}