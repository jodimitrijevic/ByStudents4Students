@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.bystudents4students.ui.user_profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.ui.common.BottomBar
import com.example.bystudents4students.ui.user_profile.components.ReportUserDialog

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UserProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: UserProfileViewModel = hiltViewModel(),
    navController: NavController
) {
    val uiState by viewModel.uiState.collectAsState()
    val reportResult by viewModel.reportResult.collectAsState()
    val scrollState = rememberScrollState()

    var showReportDialog by remember { mutableStateOf(false) }
    var showResultSnackbar by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Handle report result
    LaunchedEffect(reportResult) {
        reportResult?.let { result ->
            showReportDialog = false
            showResultSnackbar = true

            snackbarHostState.showSnackbar(
                message = result.message,
                duration = SnackbarDuration.Long
            )

            viewModel.clearReportResult()
        }
//    LaunchedEffect(Unit) {
//        viewModel.refreshProfile()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Profil studenta",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                }
            )
        },
        bottomBar = {
            BottomBar(navController = navController)
        }
    ) { paddingValues ->

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            if (uiState.errorMessage != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Greška: ${uiState.errorMessage}",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                uiState.userProfile?.let { profile ->
                    Column(
                        modifier = Modifier
                            .padding(paddingValues)
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(16.dp)
                            .verticalScroll(scrollState),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 1. Header
                        ProfileHeaderCard(profile)

                        Spacer(modifier = Modifier.height(16.dp))

                        // 2. Akademski podaci
                        AcademicInfoCard(profile)

                        Spacer(modifier = Modifier.height(16.dp))

                        // 3. Dodatni Lični podaci
                        PersonalInfoCard(profile)

                        Spacer(modifier = Modifier.height(16.dp))

                        // 4. Interesi
                        InterestsSectionCard(profile)

                        Spacer(modifier = Modifier.height(16.dp))

                        // 5. Ocene, reputacija i prijave
                        ReputationSectionCard(profile)

                        Spacer(modifier = Modifier.height(24.dp))

                        // Akcije
                        ActionButtons(
                            profile = profile,
                            blockedUserIds = uiState.blockedUserIds,
                            onBlockUser = { userIdToBlock ->
                                viewModel.blockUser(userIdToBlock)
                            },
                            onReportUser = {
                                showReportDialog = true
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Report Dialog
                    if (showReportDialog) {
                        ReportUserDialog(
                            userName = "${profile.firstName} ${profile.lastName}",
                            onDismiss = { showReportDialog = false },
                            onConfirm = { reason, description ->
                                viewModel.reportUser(profile.id, reason, description)
                            },
                            isLoading = uiState.isReporting
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileHeaderCard(profile: UserProfile) {
    val statusColor = statusToColor(profile.status)
    val painter = rememberAsyncImagePainter(model = profile.imageUrl)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier.size(100.dp).clip(CircleShape).background(Color(0xFFBBDEFB)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!profile.imageUrl.isNullOrBlank()) {
                        androidx.compose.foundation.Image(
                            painter = painter,
                            contentDescription = null,
                            modifier = Modifier.size(100.dp).clip(CircleShape)
                        )
                    } else {
                        Icon(Icons.Default.Person, null, modifier = Modifier.size(60.dp), tint = Color.Gray)
                    }
                }
                Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(Color.White).padding(2.dp)) {
                    Box(modifier = Modifier.fillMaxSize().clip(CircleShape).background(statusColor))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("${profile.firstName} ${profile.lastName}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            profile.email?.let { Text(it, color = Color.Gray, style = MaterialTheme.typography.bodyMedium) }

            profile.status?.let { status ->
                Spacer(modifier = Modifier.height(8.dp))
                Surface(color = statusColor.copy(alpha = 0.15f), shape = RoundedCornerShape(16.dp)) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        statusToIcon(status)?.let { Icon(it, null, tint = statusColor, modifier = Modifier.size(16.dp)) }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(status, color = statusColor, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
@Composable
fun AcademicInfoCard(profile: UserProfile) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.School, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Akademski podaci", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp)
            InfoItem("Univerzitet", profile.universityName ?: "Nije navedeno")
            InfoItem("Fakultet", profile.facultyName ?: "Nije navedeno")
            InfoItem("Studijski program", profile.studyProgramName ?: "Nije navedeno")
            Row {
                Box(Modifier.weight(1f)) { InfoItem("Nivo studija", profile.studyLevel ?: "N/A") }
                Box(Modifier.weight(1f)) { InfoItem("Godina", if (profile.studyYear != null) "${profile.studyYear}. godina" else "N/A") }
            }
        }
    }
}

@Composable
fun PersonalInfoCard(profile: UserProfile) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ostali podaci", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp, color = Color.LightGray)

            Row(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.weight(1f)) {
                    InfoItem(label = "Pol", value = profile.gender ?: "Nije navedeno")
                }
            }
        }
    }
}

@Composable
fun InfoItem(label: String, value: String) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontSize = 12.sp)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InterestsSectionCard(profile: UserProfile) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Interesi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(12.dp))

            if (profile.interestNames.isNullOrEmpty()) {
                Text("Nema unetih interesa", style = MaterialTheme.typography.bodyMedium, color = Color.Gray, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
            } else {
                FlowRow(modifier = Modifier.padding(top = 4.dp)) {
                    profile.interestNames.forEach { interest -> TagChip(text = interest) }
                }
            }
        }
    }
}

@Composable
fun TagChip(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.padding(end = 8.dp, bottom = 8.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ReputationSectionCard(profile: UserProfile) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Reputacija", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            ReputationRow("Kvalitet komunikacija", profile.rating1)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp)
            ReputationRow("Tačnost i pouzdanost", profile.rating2)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp)
            ReputationRow("Timski rad", profile.rating3)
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
fun ActionButtons(
    profile: UserProfile,
    blockedUserIds: Set<Int>,
    onBlockUser: (Int) -> Unit,
    onReportUser: () -> Unit
) {
    Column {
        OutlinedButton(
            onClick = onReportUser,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF2196F3))
        ) {
            Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Prijavi korisnika")
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (profile.id !in blockedUserIds) {
            Button(
                onClick = { onBlockUser(profile.id) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
            ) {
                Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Blokiraj")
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

fun statusToIcon(status: String?) = when (status) {
    "Dostupan za učenje" -> Icons.Default.Book
    "Dostupan za kafu/druženje" -> Icons.Default.Coffee
    "Nedostupan" -> Icons.Default.DoNotDisturbOn
    else -> null
}