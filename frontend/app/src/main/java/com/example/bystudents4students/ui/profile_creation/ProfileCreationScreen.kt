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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Interests
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.bystudents4students.data.model.InterestCategory
import com.example.bystudents4students.data.model.StudyProgram
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bystudents4students.ui.my_profile.TogglableChip
import com.example.bystudents4students.ui.navigation.AppDestinations

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileCreationScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    userId: Int,
    facultyId: Int,
    universityId: Int,
    navController: NavHostController
) {
    val uiState by viewModel.uiState.collectAsState()
    val profileSaved by viewModel.profileSaved.collectAsState()
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val isStudyLevelSelected = uiState.studyLevel.isNotBlank()
    val isStudyProgramSelected = uiState.selectedStudyProgramId != 0

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.setProfileImageWithValidation(uri, context)
        }
    }

    LaunchedEffect(facultyId) {
        viewModel.loadData(facultyId)
    }

    LaunchedEffect(profileSaved) {
        if (profileSaved) {
            navController.navigate(AppDestinations.HOME_ROUTE) {
                popUpTo("profile_creation") { inclusive = true }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.initializeImageValidator(context)
    }

    val studyLevelError = if (uiState.hasSubmittedAttempt && uiState.studyLevel.isBlank()) {
        "Odaberite nivo studija"
    } else null

    val studyProgramError = if (uiState.hasSubmittedAttempt && !isStudyProgramSelected && isStudyLevelSelected) {
        "Odaberite studijski program"
    } else null

    val yearOfStudyError = if (uiState.hasSubmittedAttempt && uiState.yearOfStudy == 0 && isStudyProgramSelected) {
        "Odaberite godinu studija"
    } else null

    val genderError = if (uiState.hasSubmittedAttempt && uiState.gender.isBlank()) {
        "Odaberite pol"
    } else null

    val statusError = if (uiState.hasSubmittedAttempt && uiState.userStatus == "Odaberite status aktivnosti") {
        "Odaberite status aktivnosti"
    } else null

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Kreiraj profil") }
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .navigationBarsPadding()
            ) {
                uiState.generalErrorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                uiState.successMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { viewModel.submitProfile(userId, context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !uiState.isLoading
                ) {
                    Text(if (uiState.isLoading) "Čuvanje..." else "Sačuvaj i nastavi")
                }
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Osnovni podaci",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {

                        ProfileImagePicker(
                            imageUri = uiState.profileImageUri,
                            onPickImage = { launcher.launch("image/*") },
                            onRemoveImage = { viewModel.setProfileImage(null) },
                            isValidatingImage = uiState.isValidatingImage,
                            imageValidationError = uiState.imageValidationError
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        if (uiState.hasSubmittedAttempt && uiState.profileImageUri == null) {
                            Text(
                                text = "Profilna slika je obavezna",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        } else {
                            Text(
                                text = "Dodajte profilnu sliku kako bi vas drugi lakše prepoznali",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = uiState.firstName,
                            onValueChange = viewModel::setFirstName,
                            label = { Text("Ime") },
                            isError = uiState.firstNameError != null,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        uiState.firstNameError?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = uiState.lastName,
                            onValueChange = viewModel::setLastName,
                            label = { Text("Prezime") },
                            isError = uiState.lastNameError != null,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        uiState.lastNameError?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        DropdownField(
                            label = "Pol",
                            options = uiState.genders,
                            selectedOption = uiState.gender,
                            onSelect = { viewModel.setGender(it) },
                            enabled = true,
                            showErrorMessage = genderError != null,
                            errorMessage = genderError ?: ""
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Studije",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    DropdownField(
                        label = "Nivo studija",
                        options = uiState.studyLevels,
                        selectedOption = uiState.studyLevel,
                        onSelect = { viewModel.setStudyLevel(it) },
                        enabled = true,
                        showErrorMessage = studyLevelError != null,
                        errorMessage = studyLevelError ?: ""
                    )

                    ProgramDropdown(
                        programs = viewModel.filteredPrograms,
                        selectedId = uiState.selectedStudyProgramId,
                        onSelect = { viewModel.setStudyProgram(it) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = isStudyLevelSelected,
                        showErrorMessage = studyProgramError != null,
                        errorMessage = studyProgramError ?: ""
                    )

                    DropdownField(
                        label = "Godina studija",
                        options = viewModel.filteredYearsOfStudy.map { it.toString() },
                        selectedOption = if (uiState.yearOfStudy > 0) uiState.yearOfStudy.toString() else "",
                        onSelect = { viewModel.setYearOfStudy(it.toIntOrNull() ?: 0) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = isStudyLevelSelected && isStudyProgramSelected,
                        showErrorMessage = yearOfStudyError != null,
                        errorMessage = yearOfStudyError ?: ""
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Circle,
                            contentDescription = null,
                            tint = when (uiState.userStatus) {
                                "Dostupan za učenje" -> Color(0xFF1E88E5)
                                "Dostupan za kafu/druženje" -> Color(0xFF2E7D32)
                                "Nedostupan" -> Color(0xFFC62828)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = "Status aktivnosti",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Text(
                        text = "Govori drugima da li si trenutno dostupan za druženje ili učenje.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    DropdownField(
                        label = "Status",
                        options = uiState.availableStatuses,
                        selectedOption = uiState.userStatus,
                        onSelect = { viewModel.setStatus(it) },
                        enabled = true,
                        showErrorMessage = statusError != null,
                        errorMessage = statusError ?: ""
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Interests,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Interesovanja",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    CreateProfileInterestsCard(
                        categories = uiState.interestCategories,
                        selectedInterests = uiState.selectedInterestIds,
                        onToggle = viewModel::toggleInterest
                    )
                }
            }

            if (uiState.hasSubmittedAttempt && uiState.selectedInterestIds.isEmpty()) {
                Text(
                    text = "Izaberite bar jedno interesovanje",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ProfileImagePicker(
    imageUri: Uri?,
    onPickImage: () -> Unit,
    onRemoveImage: () -> Unit,
    isValidatingImage: Boolean = false,
    imageValidationError: String? = null,
    hasSubmittedAttempt: Boolean = false  // ДОДАТО: Нови параметар
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(100.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = when {
                            imageValidationError != null -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        },
                        shape = CircleShape
                    )
                    .clickable(enabled = imageUri == null && !isValidatingImage) { onPickImage() }
                    .align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isValidatingImage -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(40.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    imageUri == null -> {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Default profile image",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            modifier = Modifier.size(70.dp)
                        )
                    }
                    else -> {
                        AsyncImage(
                            model = imageUri,
                            contentDescription = "Profile image",
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .shadow(4.dp, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            if (!isValidatingImage && imageUri != null) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(
                            color = Color.Black.copy(alpha = 0.3f),
                            shape = CircleShape
                        )
                        .clickable { onRemoveImage() }
                        .align(Alignment.BottomEnd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove image",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            if (!isValidatingImage && imageUri == null) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        )
                        .clickable { onPickImage() }
                        .align(Alignment.BottomEnd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add image",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Порука о валидацији
        when {
            imageValidationError != null -> {
                Text(
                    text = imageValidationError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            isValidatingImage -> {
                Text(
                    text = "Provera slike...",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            imageUri == null && hasSubmittedAttempt -> {  // ИЗМЕЊЕНО: Користи параметар
                Text(
                    text = "Profilna slika je obavezna",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            imageUri == null -> {
                Text(
                    text = "Dodajte portret kako bi vas drugi lakše prepoznali",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
            }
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
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showErrorMessage: Boolean = false,
    errorMessage: String = "",
) {
    var expanded by remember { mutableStateOf(false) }
    var triedToOpen by remember { mutableStateOf(false) }

    val isSelected = selectedOption.isNotBlank()
    val displayText = if (isSelected) selectedOption else "Odaberite $label"

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            if (enabled) {
                expanded = !expanded
            } else {
                triedToOpen = true
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        val textColor = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        val fontStyle = if (enabled) FontStyle.Normal else FontStyle.Italic

        OutlinedTextField(
            value = displayText,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            trailingIcon = {
                Icon(
                    imageVector = if (expanded)
                        Icons.Filled.KeyboardArrowUp
                    else
                        Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Zatvori meni" else "Otvori meni",
                    tint = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                )
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = if (enabled) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                focusedLabelColor = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                unfocusedLabelColor = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                focusedTrailingIconColor = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                unfocusedTrailingIconColor = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                unfocusedTextColor = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            ),
            textStyle = LocalTextStyle.current.copy(
                color = textColor,
                fontStyle = fontStyle
            ),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        if (enabled) {
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.menuAnchor()
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        onClick = {
                            onSelect(option)
                            expanded = false
                            triedToOpen = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }

    if (showErrorMessage && triedToOpen) {
        Text(
            text = errorMessage,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(start = 8.dp, top = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramDropdown(
    programs: List<StudyProgram>,
    selectedId: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showErrorMessage: Boolean = false,
    errorMessage: String = "",
) {
    var expanded by remember { mutableStateOf(false) }
    var triedToOpen by remember { mutableStateOf(false) }

    val selectedName = programs.find { it.id == selectedId }?.name ?: ""
    val isSelected = selectedName.isNotBlank()
    val displayText = if (isSelected) selectedName else "Odaberite Studijski program"

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            if (enabled) {
                expanded = !expanded
            } else {
                triedToOpen = true
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        val textColor = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        val fontStyle = if (enabled) FontStyle.Normal else FontStyle.Italic

        OutlinedTextField(
            value = displayText,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = {
                Text(
                    "Studijski program",
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                )
            },
            trailingIcon = {
                Icon(
                    imageVector = if (expanded)
                        Icons.Filled.KeyboardArrowUp
                    else
                        Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Zatvori meni" else "Otvori meni",
                    tint = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                )
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = if (enabled) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                focusedLabelColor = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                unfocusedLabelColor = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                focusedTrailingIconColor = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                unfocusedTrailingIconColor = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                unfocusedTextColor = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            ),
            textStyle = LocalTextStyle.current.copy(
                color = textColor,
                fontStyle = fontStyle
            ),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        if (enabled) {
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.menuAnchor()
            ) {
                programs.forEachIndexed { _, program ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = program.name,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        onClick = {
                            onSelect(program.id)
                            expanded = false
                            triedToOpen = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }

    if (showErrorMessage && triedToOpen) {
        Text(
            text = errorMessage,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(start = 8.dp, top = 4.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateProfileInterestsCard(
    categories: List<InterestCategory>,
    selectedInterests: Set<Int>,
    onToggle: (Int) -> Unit
) {
    if (categories.isEmpty()) return

    val showError = selectedInterests.isEmpty()

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (showError) 1.dp else 0.dp,
                color = if (showError) MaterialTheme.colorScheme.error else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
    ){
        Column(modifier = Modifier.padding(16.dp)) {
            categories.forEach { category ->
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    category.interests.forEach { interest ->
                        TogglableChip(
                            text = interest.name,
                            isSelected = selectedInterests.contains(interest.id),
                            onClick = { onToggle(interest.id) }
                        )
                    }
                }
            }
        }
    }
}