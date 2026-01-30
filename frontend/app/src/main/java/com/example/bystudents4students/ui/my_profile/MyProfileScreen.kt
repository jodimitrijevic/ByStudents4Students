package com.example.bystudents4students.ui.my_profile

import android.app.Activity
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil.compose.AsyncImage
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.ui.common.BottomBar
import com.example.bystudents4students.ui.navigation.AppDestinations
import java.io.File
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.style.TextAlign
import com.example.bystudents4students.ui.user_profile.statusToIcon

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MyProfileScreen(
    viewModel: MyProfileViewModel = hiltViewModel(),
    navController: NavController,
    onNavigateToBlockedUsers: (Int) -> Unit,
    onNavigateToHistory: (Int) -> Unit,
    onNavigateToActiveMeetings: (Int) -> Unit,
    onLogout: () -> Unit = {}
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    var showSuccessSnackbar by remember { mutableStateOf(false) }
    var showErrorSnackbar by remember { mutableStateOf(false) }

    LaunchedEffect(navBackStackEntry) {
        viewModel.loadProfileAndData()
    }

    uiState.errorMessage?.let {
        LaunchedEffect(it) {
            showErrorSnackbar = true
            viewModel.clearMessages()
        }
    }

    uiState.successMessage?.let {
        LaunchedEffect(it) {
            showSuccessSnackbar = true
            viewModel.clearMessages()
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(showSuccessSnackbar) {
        if (showSuccessSnackbar) {
            snackbarHostState.showSnackbar(
                message = "Profil uspešno ažuriran!",
                duration = SnackbarDuration.Short
            )
            showSuccessSnackbar = false
        }
    }

    LaunchedEffect(showErrorSnackbar) {
        if (showErrorSnackbar) {
            snackbarHostState.showSnackbar(
                message = uiState.errorMessage ?: "Greška",
                duration = SnackbarDuration.Short
            )
            showErrorSnackbar = false
        }
    }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.initializeImageValidator(context)
    }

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
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Moj Profil",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        },
        bottomBar = {
            BottomBar(navController = navController)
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
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileHeader(
                    profile = uiState.userProfile,
                    selectedImageFile = uiState.selectedImageFile,
                    onImageSelected = { file ->
                        viewModel.onImageSelectedWithValidation(file, context)
                    },
                    status = uiState.userStatus,
                    isValidatingImage = uiState.isValidatingImage,
                    imageValidationError = uiState.imageValidationError
                )

                Spacer(modifier = Modifier.height(16.dp))

                EditableInfoCard(uiState, viewModel)

                Spacer(modifier = Modifier.height(16.dp))

                EditableAcademicCard(uiState, viewModel)

                Spacer(modifier = Modifier.height(16.dp))

                EditableInterestsCard(uiState, viewModel)

                Spacer(modifier = Modifier.height(16.dp))

                ReputationCard(uiState)

                Spacer(modifier = Modifier.height(16.dp))

                SettingsCard(
                    onNavigateToBlockedUsers = {
                        onNavigateToBlockedUsers(uiState.userProfile?.id ?: viewModel.currentUserId)
                    },
                    onNavigateToHistory = {
                        onNavigateToHistory(uiState.userProfile?.id ?: viewModel.currentUserId)
                    },
                    onNavigateToActiveMeetings = {
                        onNavigateToActiveMeetings(uiState.userProfile?.id ?: viewModel.currentUserId)
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                val canSave = !uiState.isSaving &&
                        uiState.hasValidImage &&
                        !uiState.isValidatingImage

                Button(
                    onClick = viewModel::saveProfile,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    enabled = canSave
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text("Sačuvaj promene")
                    }
                }

                if (!canSave && !uiState.isSaving) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when {
                            uiState.isValidatingImage -> "Provera slike u toku..."
                            !uiState.hasValidImage && uiState.imageValidationError != null ->
                                "Molimo ispravite grešku sa slikom pre čuvanja"
                            else -> ""
                        },
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.logout {
                            navController.navigate("start") {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE53935),
                        contentColor = Color.White
                    ),
                    enabled = !(viewModel.uiState.collectAsState().value.isLoading)
                ) {
                    if (viewModel.uiState.collectAsState().value.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Odjava")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Odjavi se")
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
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

@Composable
fun ProfileHeader(
    profile: UserProfile?,
    selectedImageFile: File?,
    onImageSelected: (File?) -> Unit,
    status: String?,
    isValidatingImage: Boolean = false,
    imageValidationError: String? = null
) {
    val context = LocalContext.current
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            imageUri = it
            val file = uriToFile(context, it)
            onImageSelected(file)
        }
    }

    val displayImageUrl = when {
        imageUri != null -> imageUri.toString()
        selectedImageFile != null -> Uri.fromFile(selectedImageFile).toString()
        !profile?.imageUrl.isNullOrBlank() -> profile.imageUrl
        else -> null
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        .clickable(enabled = !isValidatingImage) {
                            imagePickerLauncher.launch("image/*")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isValidatingImage -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(40.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        displayImageUrl != null -> {
                            AsyncImage(
                                model = displayImageUrl,
                                contentDescription = "Profilna slika",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        else -> {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(45.dp)
                            )
                        }
                    }
                }

                if (!isValidatingImage) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 4.dp, y = 4.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable { imagePickerLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Izmeni sliku",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "${profile?.firstName ?: "Korisnik"} ${profile?.lastName ?: ""}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                status?.let { currentStatus ->
                    val statusColor = statusToColor(currentStatus)
                    val statusIcon = statusToIcon(currentStatus)

                    Surface(
                        color = statusColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .clickable {
                                Toast.makeText(context, currentStatus, Toast.LENGTH_SHORT).show()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            statusIcon?.let { icon ->
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }

                            Text(
                                text = currentStatus,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = statusColor
                            )
                        }
                    }
                } ?: run {
                    Text(
                        text = "Status nije postavljen",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (imageValidationError != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = imageValidationError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        } else if (isValidatingImage) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Provera slike...",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

fun uriToFile(context: android.content.Context, uri: Uri): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val tempFile = File.createTempFile("profile_image", ".jpg", context.cacheDir)
        tempFile.outputStream().use { outputStream ->
            inputStream?.copyTo(outputStream)
        }
        tempFile
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Composable
fun EditableInfoCard(uiState: MyProfileUiState, viewModel: MyProfileViewModel) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Lični Podaci",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            EditableTextField(
                label = "Ime",
                value = uiState.firstName,
                onValueChange = viewModel::onFirstNameChange,
                isError = uiState.firstNameError != null,
                errorMessage = uiState.firstNameError
            )

            EditableTextField(
                label = "Prezime",
                value = uiState.lastName,
                onValueChange = viewModel::onLastNameChange,
                isError = uiState.lastNameError != null,
                errorMessage = uiState.lastNameError
            )

            ReadOnlyField(label = "Fakultet", value = uiState.facultyName)
            ReadOnlyField(label = "Univerzitet", value = uiState.universityName)

            DropdownSelector(
                label = "Pol",
                selectedValue = uiState.gender,
                options = uiState.genders,
                onValueSelected = viewModel::onGenderChange
            )

            DropdownSelector(
                label = "Status dostupnosti",
                selectedValue = if (uiState.userStatus.isBlank())
                    "Izaberite status"
                else
                    uiState.userStatus,
                options = uiState.availableStatuses,
                onValueSelected = { selectedStatus ->
                    viewModel.onStatusChange(selectedStatus)
                }
            )
        }
    }
}

@Composable
fun EditableAcademicCard(uiState: MyProfileUiState, viewModel: MyProfileViewModel) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Akademski Podaci",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            DropdownSelector(
                label = "Nivo Studija",
                selectedValue = uiState.selectedStudyLevel ?: "",
                options = uiState.studyLevels,
                onValueSelected = viewModel::onStudyLevelChange
            )

            StudyProgramDropdown(
                programs = uiState.allStudyPrograms,
                selectedProgram = uiState.selectedStudyProgram,
                onProgramSelected = viewModel::onStudyProgramChange,
                enabled = uiState.selectedStudyLevel != null,
                isLoading = uiState.isLoadingPrograms
            )

            DropdownSelector(
                label = "Godina Studija",
                selectedValue = if (uiState.selectedStudyYear != null && uiState.selectedStudyYear!! > 0)
                    "${uiState.selectedStudyYear}. Godina" else "",
                options = uiState.studyYears.map { "$it. Godina" },
                onValueSelected = { selected ->
                    val year = selected.split(".")[0].toIntOrNull() ?: 1
                    viewModel.onStudyYearChange(year)
                },
                enabled = uiState.selectedStudyProgram != null,
                isLoading = uiState.isLoadingYears
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditableInterestsCard(uiState: MyProfileUiState, viewModel: MyProfileViewModel) {

    val isError = uiState.interestsError != null && uiState.selectedInterestIds.isEmpty()
    val borderStroke = if (isError) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.error)
    } else {
        null
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = borderStroke,
        modifier = Modifier.fillMaxWidth().animateContentSize()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Interesi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (uiState.interestsError != null && uiState.selectedInterestIds.isEmpty()) {
                Text(
                    text = uiState.interestsError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    textAlign = TextAlign.Start
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            uiState.interestCategories.forEach { (categoryName, interests) ->
                Text(
                    categoryName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    interests.forEach { interest ->
                        TogglableChip(
                            text = interest.name,
                            isSelected = uiState.selectedInterestIds.contains(interest.id),
                            onClick = { viewModel.onInterestToggle(interest.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReputationCard(uiState: MyProfileUiState) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Ocene i reputacija",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            ReputationRow("Kvalitet komunikacije", uiState.userProfile?.rating1)
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )

            ReputationRow("Tačnost i pouzdanost", uiState.userProfile?.rating2)
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )

            ReputationRow("Timski rad", uiState.userProfile?.rating3)
        }
    }
}

@Composable
fun SettingsCard(
    onNavigateToBlockedUsers: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToActiveMeetings: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
                "Ostalo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            SettingsItem(
                Icons.Default.Block,
                "Blokirani korisnici",
                onClick = onNavigateToBlockedUsers
            )
            SettingsItem(
                Icons.Default.ChatBubble,
                "Aktivni sastanci",
                onClick = onNavigateToActiveMeetings
            )
            SettingsItem(
                Icons.Default.History,
                "Istorija sastanaka",
                onClick = onNavigateToHistory
            )
        }
    }
}

@Composable
fun EditableTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            isError = isError,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = if (errorMessage != null) 4.dp else 12.dp),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                errorBorderColor = MaterialTheme.colorScheme.error
            )
        )

        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
            )
        }
    }
}

@Composable
fun ReadOnlyField(label: String, value: String) {
    val basePrimary = MaterialTheme.colorScheme.primary

    OutlinedTextField(
        value = value,
        onValueChange = {},
        label = {
            Text(
                text = label,
                color = basePrimary.copy(alpha = 0.7f)
            )
        },
        readOnly = true,
        enabled = false,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(

            disabledContainerColor = basePrimary.copy(alpha = 0.05f),
            disabledBorderColor = basePrimary.copy(alpha = 0.2f),

            disabledTextColor = MaterialTheme.colorScheme.onSurface,
            disabledLabelColor = basePrimary.copy(alpha = 0.7f),
            focusedBorderColor = basePrimary.copy(alpha = 0.2f),
            unfocusedBorderColor = basePrimary.copy(alpha = 0.2f)
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelector(
    label: String,
    selectedValue: String,
    options: List<String>,
    onValueSelected: (String) -> Unit,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selectedValue.ifEmpty { "Odaberite $label" },
            onValueChange = { },
            label = { Text(label) },
            enabled = enabled,
            trailingIcon = {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp))
                } else {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                }
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyProgramDropdown(
    programs: List<StudyProgram>,
    selectedProgram: StudyProgram?,
    onProgramSelected: (StudyProgram) -> Unit,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selectedProgram?.name ?: "Odaberite program",
            onValueChange = { },
            label = { Text("Studijski Program") },
            enabled = enabled,
            trailingIcon = {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp))
                } else {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                }
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            if (programs.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("Nema dostupnih programa") },
                    onClick = {},
                    enabled = false
                )
            } else {
                programs.forEach { program ->
                    DropdownMenuItem(
                        text = { Text(program.name) },
                        onClick = {
                            onProgramSelected(program)
                            expanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }
    }
}

@Composable
fun TogglableChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val basePrimary = MaterialTheme.colorScheme.primary

    val backgroundColor by animateColorAsState(
        if (isSelected)
            basePrimary.copy(alpha = 0.12f)
        else
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    )

    val contentColor by animateColorAsState(
        if (isSelected)
            basePrimary
        else
            MaterialTheme.colorScheme.onSurfaceVariant
    )

    val borderColor by animateColorAsState(
        if (isSelected)
            basePrimary.copy(alpha = 0.5f)
        else
            Color.Transparent
    )

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = basePrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }

            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor
            )
        }
    }
}

@Composable
fun ReputationRow(label: String, value: Double?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = value?.let { actualValue ->
                when (actualValue) {
                    in 4.5..5.0 -> "Odlična"
                    in 3.5..< 4.5 -> "Dobra"
                    in 2.5..< 3.5 -> "Prosečna"
                    in 1.0..< 2.5 -> "Loša"
                    else -> "Neocenjeno"
                }
            } ?: "Neocenjeno",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun SettingsItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(16.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Dalje",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}