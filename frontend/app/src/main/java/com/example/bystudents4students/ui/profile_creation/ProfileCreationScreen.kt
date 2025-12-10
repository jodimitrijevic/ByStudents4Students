package com.example.bystudents4students.ui.profile_creation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import android.net.Uri
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileCreationScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    facultyId: Int = 7
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.setProfileImage(uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadData(facultyId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kreiraj Profil") },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Button(
                onClick = {
                    if (uiState.isFormValid) {
                        val request = viewModel.gatherProfileData()
                        viewModel.submitProfile(3, request) // Postavi pravi userId
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("Molimo popunite sva obavezna polja.")
                        }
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

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { launcher.launch("image/*") }
                    .padding(vertical = 8.dp)
            ) {
                ProfileImagePicker(
                    imageUri = uiState.profileImageUri,
                    onPickImage = {}
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Otpremi profilnu sliku",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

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
    if (categories.isEmpty()) return

    categories.forEach { category ->
        Text(
            category.name,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .padding(top = 8.dp, bottom = 4.dp)
                .fillMaxWidth()
        )

        val interests = category.interests
        val chunked = interests.chunked((interests.size + 1) / 2)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            chunked.forEach { columnInterests ->
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    columnInterests.forEach { interest ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggle(interest.id) }
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = selectedInterests.contains(interest.id),
                                onCheckedChange = { onToggle(interest.id) },
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                interest.name,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileImagePicker(
    imageUri: Uri?,
    onPickImage: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(120.dp)
            .clip(CircleShape)
            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
            .clickable { onPickImage() },
        contentAlignment = Alignment.Center
    ) {
        if (imageUri == null) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Default profile image",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(80.dp)
            )
        } else {
            AsyncImage(
                model = imageUri,
                contentDescription = "Profile image",
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
    }
}