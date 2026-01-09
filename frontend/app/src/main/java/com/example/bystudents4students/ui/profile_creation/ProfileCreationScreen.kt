package com.example.bystudents4students.ui.profile_creation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.bystudents4students.data.model.InterestCategory
import com.example.bystudents4students.data.model.StudyProgram
import androidx.hilt.navigation.compose.hiltViewModel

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
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.setProfileImage(uri)
        }
    }

    LaunchedEffect(facultyId) {
        viewModel.loadData(facultyId)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Kreiraj Profil") }
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .navigationBarsPadding()
            ) {
                uiState.generalErrorMessage?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp, top = 8.dp)
                    )
                }
                uiState.successMessage?.let { success ->
                    Text(
                        text = success,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp, top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { viewModel.submitProfile(userId, context) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(if (uiState.isLoading) "Čuvanje..." else "Sačuvaj i nastavi")
                }
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(scrollState)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ProfileImagePicker(
                        imageUri = uiState.profileImageUri,
                        onPickImage = {
                            launcher.launch("image/*")
                        },
                        onRemoveImage = {
                            viewModel.setProfileImage(null)
                        }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    if (uiState.hasSubmittedAttempt && uiState.profileImageUri == null) {
                        Text(
                            text = uiState.profileImageError ?: "Profilna slika je obavezna",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    } else {
                        Text(
                            text = "Profilna slika je obavezna",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = uiState.firstName,
                        onValueChange = viewModel::setFirstName,
                        label = { Text("Ime") },
                        isError = uiState.firstNameError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    uiState.firstNameError?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = uiState.lastName,
                        onValueChange = viewModel::setLastName,
                        label = { Text("Prezime") },
                        isError = uiState.lastNameError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    uiState.lastNameError?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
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
                    DropdownField(
                        label = "Status",
                        options = uiState.availableStatuses,
                        selectedOption = uiState.userStatus,
                        onSelect = { viewModel.setStatus(it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    InterestsSelection(
                        categories = uiState.interestCategories,
                        selectedInterests = uiState.selectedInterestIds,
                        onToggle = viewModel::toggleInterest
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ProfileImagePicker(
    imageUri: Uri?,
    onPickImage: () -> Unit,
    onRemoveImage: () -> Unit
) {
    Box(
        modifier = Modifier.size(130.dp),
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                .clickable(enabled = imageUri == null) { onPickImage() }
                .align(Alignment.Center),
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

        Box(
            modifier = Modifier
                .size(28.dp)
                .background(
                    color = if (imageUri == null)
                        MaterialTheme.colorScheme.primary
                    else
                        Color.Black.copy(alpha = 0.35f),
                    shape = CircleShape
                )
                .clickable {
                    if (imageUri == null) onPickImage() else onRemoveImage()
                }
                .align(Alignment.BottomEnd),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (imageUri == null) Icons.Default.Add else Icons.Default.Close,
                contentDescription = if (imageUri == null) "Add image" else "Remove image",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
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
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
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
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = programs.find { it.id == selectedId }?.name ?: "Odaberite studijski program"

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text("studijski program") },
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
    categories: List<InterestCategory>,
    selectedInterests: Set<Int>,
    onToggle: (Int) -> Unit
) {
    if (categories.isEmpty()) return

    categories.forEach { category ->
        Text(
            category.name,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp)
                .wrapContentWidth(Alignment.CenterHorizontally)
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