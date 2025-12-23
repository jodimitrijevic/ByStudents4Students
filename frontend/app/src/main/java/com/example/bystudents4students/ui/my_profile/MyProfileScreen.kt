package com.example.bystudents4students.ui.my_profile

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.UserProfile

val studyLevels = listOf("Osnovne studije", "Master studije", "Doktorske studije")
val studyYears = (1..6).toList()
val genders = listOf("Muški", "Ženski", "Ne želim da navedem")
val learningStyles = listOf("Vizuelni", "Auditivni", "Kinestetički", "Čitanje/Pisanje")
val groupActivities = listOf("Grupni Rad", "Prezentacije", "Diskusije", "Mentorsko Učenje")
val statuses = listOf("Dostupna za učenje", "Zauzeta", "Offline")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MyProfileScreen(
    viewModel: MyProfileViewModel = hiltViewModel(),
    onNavigateToBlockedUsers: (Int) -> Unit,
    onNavigateToHistory: (Int) -> Unit,
    onNavigateToActiveMeetings: (Int) -> Unit
) {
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
                title = { Text(text = "Moj Profil", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = { /* TODO: Navigacija nazad */ }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                }
            )
        },
        bottomBar = {
            BottomNavigationBar()
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .background(Color(0xFFF5F5F5))
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Header (Slika, Ime, Mesto)
                ProfileHeader(uiState.userProfile)

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Lični Podaci - EDITABLE
                EditableInfoCard(uiState, viewModel)

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Akademski Podaci - EDITABLE
                EditableAcademicCard(uiState, viewModel)

                Spacer(modifier = Modifier.height(16.dp))

                // 4. Interesi - EDITABLE
                EditableInterestsCard(uiState, viewModel)

                Spacer(modifier = Modifier.height(16.dp))

                // 5. Ostali (Status, Aktivnosti, Stil) - Read-only ili sa fiksnim listama
                OtherInfoCard(uiState)

                Spacer(modifier = Modifier.height(16.dp))

                // 6. Ocene i reputacija
                ReputationCard(uiState)

                Spacer(modifier = Modifier.height(16.dp))

                // 7. Ostalo (Blokirani, Sastanci, Odjava)
                SettingsCard(
                    onNavigateToBlockedUsers = {
                        onNavigateToBlockedUsers(uiState.userProfile?.id ?: viewModel.currentUserId)
                    },
                    onNavigateToHistory = {
                        val userId = uiState.userProfile?.id ?: viewModel.currentUserId
                        onNavigateToHistory(userId)
                    },
                    onNavigateToActiveMeetings = {
                        val userId = uiState.userProfile?.id ?: viewModel.currentUserId
                        onNavigateToActiveMeetings(userId)
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Dugme za čuvanje
                Button(
                    onClick = viewModel::saveProfile,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = !uiState.isSaving
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Sačuvaj promene")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Dugme za Odjavu
                Button(
                    onClick = { /* TODO: Logout */ },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Odjava")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Odjavi se")
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun ProfileHeader(profile: UserProfile?) {
    val baseUrl = "http://10.0.2.2:5049"
    val fullImageUrl = profile?.imageUrl?.let { "$baseUrl$it" }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .background(Color(0xFFBBDEFB)),
            contentAlignment = Alignment.Center
        ) {
            if (fullImageUrl != null) {
                AsyncImage(
                    model = fullImageUrl,
                    contentDescription = "Profilna slika",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(45.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = "${profile?.firstName ?: "Korisnik"} ${profile?.lastName ?: ""}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun EditableInfoCard(uiState: MyProfileUiState, viewModel: MyProfileViewModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Lični Podaci", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(16.dp))

            // Ime
            EditableTextField(
                label = "Ime",
                value = uiState.firstName,
                onValueChange = viewModel::onFirstNameChange
            )

            // Prezime
            EditableTextField(
                label = "Prezime",
                value = uiState.lastName,
                onValueChange = viewModel::onLastNameChange
            )

            // Fiksni podaci (kao na slici)
            ReadOnlyField(label = "Fakultet", value = uiState.facultyName)
            ReadOnlyField(label = "Univerzitet", value = uiState.universityName)
            //ReadOnlyField(label = "Grad", value = "Novi Sad")

            // Pol (Gender)
            DropdownSelector(
                label = "Pol",
                selectedValue = uiState.gender,
                options = genders,
                onValueSelected = viewModel::onGenderChange
            )
        }
    }
}

@Composable
fun EditableAcademicCard(uiState: MyProfileUiState, viewModel: MyProfileViewModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Akademski Podaci", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(16.dp))

            StudyProgramDropdown(uiState.allStudyPrograms, uiState.studyProgramName, viewModel::onStudyProgramChange)

            DropdownSelector(
                label = "Nivo Studija",
                selectedValue = uiState.studyLevel,
                options = studyLevels,
                onValueSelected = viewModel::onStudyLevelChange
            )
            DropdownSelector(
                label = "Godina Studija",
                selectedValue = if (uiState.studyYear > 0) "${uiState.studyYear}. Godina" else "",
                options = studyYears.map { "$it. Godina" },
                onValueSelected = { selected ->
                    val year = selected.split(".")[0].toIntOrNull() ?: 1
                    viewModel.onStudyYearChange(year)
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditableInterestsCard(uiState: MyProfileUiState, viewModel: MyProfileViewModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Interesi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(16.dp))

            Text("Akademski Interesi", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            FlowRow(modifier = Modifier.padding(top = 8.dp)) {
                uiState.allInterests.forEach { interest ->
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

@Composable
fun OtherInfoCard(uiState: MyProfileUiState) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Tipovi Aktivnosti", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            FlowRow(modifier = Modifier.padding(top = 8.dp)) {
                groupActivities.forEach { activity -> ReadOnlyChip(text = activity, color = Color(0xFFE3F2FD)) }
            }
            Spacer(modifier = Modifier.height(12.dp))

            Text("Stil Učenja", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            FlowRow(modifier = Modifier.padding(top = 8.dp)) {
                learningStyles.forEach { style -> ReadOnlyChip(text = style, color = Color(0xFFFFF3E0)) }
            }
            Spacer(modifier = Modifier.height(12.dp))

//            DropdownSelector(
//                label = "Status",
//                selectedValue = uiState.userProfile?.status ?: statuses.first(),
//                options = statuses,
//                onValueSelected = { /* TODO: Implement status update if required, not in UserUpdateDTO */ }
//            )
        }
    }
}

@Composable
fun ReputationCard(uiState: MyProfileUiState) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Ocene i reputacija", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(16.dp))

            ReputationRow("Kvalitet komunikacije", uiState.userProfile?.rating1)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp, color = Color.LightGray)

            ReputationRow("Tačnost i pouzdanost", uiState.userProfile?.rating2)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp, color = Color.LightGray)

            ReputationRow("Timski rad", uiState.userProfile?.rating3)
        }
    }
}

@Composable
fun SettingsCard(onNavigateToBlockedUsers: () -> Unit, onNavigateToHistory: () -> Unit,onNavigateToActiveMeetings: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text("Ostalo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(modifier = Modifier.height(8.dp))

            SettingsItem(Icons.Default.Block, "Blokirani korisnici", onClick = onNavigateToBlockedUsers)
            SettingsItem(Icons.Default.ChatBubble, "Aktivni sastanci", onClick = onNavigateToActiveMeetings)
            SettingsItem(Icons.Default.History, "Istorija sastanaka", onClick = onNavigateToHistory)
        }
    }
}

// --- REUSABLE COMPONENTS ---

@Composable
fun EditableTextField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.LightGray
        )
    )
}

@Composable
fun ReadOnlyField(label: String, value: String) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        label = { Text(label) },
        readOnly = true,
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            disabledContainerColor = Color(0xFFF0F0F0),
            disabledBorderColor = Color.LightGray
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
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selectedValue,
            onValueChange = { },
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyProgramDropdown(programs: List<StudyProgram>, currentProgramName: String, onProgramSelected: (StudyProgram) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
    ) {
        OutlinedTextField(
            readOnly = true,
            value = currentProgramName.ifEmpty { "Odaberite program" },
            onValueChange = { },
            label = { Text("Studijski Program") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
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

@Composable
fun TogglableChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color(0xFFEEEEEE)
    val textColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else Color.Black

    Surface(
        color = color,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .padding(end = 8.dp, bottom = 8.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSelected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor
            )
        }
    }
}

@Composable
fun ReadOnlyChip(text: String, color: Color) {
    Surface(
        color = color,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.padding(end = 8.dp, bottom = 8.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Black.copy(alpha = 0.8f)
        )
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
                    else -> "N/A"
                }
            } ?: "N/A", // Ako je 'value' null, koristi "N/A"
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
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Dalje")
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
            icon = { Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Messages") },
            label = { Text("Poruke") },
            selected = false,
            onClick = { }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.AddBox, contentDescription = "Create") },
            label = { Text("Kreiraj") },
            selected = false,
            onClick = { }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profil") },
            selected = true,
            onClick = { }
        )
    }
}