package com.example.bystudents4students.ui.blocked_users

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bystudents4students.data.model.BlockedUser
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.font.FontWeight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockedUsersScreen(
    viewModel: BlockedUsersViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {} // Za navigaciju nazad
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Blokirani korisnici", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.errorMessage != null -> {
                    Text(
                        text = "Greška: ${uiState.errorMessage}",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center).padding(16.dp)
                    )
                }
                uiState.blockedUsers.isEmpty() -> {
                    Text(
                        text = "Lista blokiranih korisnika je prazna.",
                        color = Color.Gray,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(contentPadding = PaddingValues(16.dp)) {
                        items(uiState.blockedUsers, key = { it.id }) { user ->
                            BlockedUserItem(
                                user = user,
                                onUnblockClick = viewModel::unblockUser,
                                isUnblocking = uiState.isUnblocking // Opcionalno, za onemogućavanje dugmića
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BlockedUserItem(
    user: BlockedUser,
    onUnblockClick: (Int) -> Unit,
    isUnblocking: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Slika i Ime
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Placeholder za sliku (u produkciji koristiti Coil/Glide sa user.imageUrl)
                UserProfileImage(user.imageUrl)

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "${user.firstName} ${user.lastName}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
            }

            // Dugme Odblokiraj
            OutlinedButton(
                onClick = { onUnblockClick(user.id) },
                enabled = !isUnblocking,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Odblokiraj")
            }
        }
    }
}

@Composable
fun UserProfileImage(imageUrl: String?) {
    // Ovo je pojednostavljena verzija sa ikonom. 
    // U realnoj aplikaciji ovde bi koristio AsyncImage (Coil/Glide)
    val painter: Painter = rememberVectorPainter(Icons.Default.Person)

    Surface(
        shape = CircleShape,
        modifier = Modifier.size(50.dp),
        color = Color(0xFFBBDEFB) // Plava pozadina za placeholder
    ) {
        Image(
            painter = painter,
            contentDescription = "Profilna slika",
            modifier = Modifier.padding(8.dp),
            alignment = Alignment.Center
        )
    }
}

// --- Potrebna izmena na MyProfileScreen ---
// Moramo ažurirati MyProfileScreen da navigira na BlockedUsersScreen.

/* Prethodno u MyProfileScreen.kt:

@Composable
fun SettingsItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) { ... }

Mora se izmeniti:
*/

// Pretpostavimo da MyProfileScreen prima onNavigateToBlockedUsers kao argument
/*
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyProfileScreen(
    viewModel: MyProfileViewModel = hiltViewModel(),
    onNavigateToBlockedUsers: () -> Unit // NOVO
) {
    // ...
    // Unutar funkcije SettingsCard:
    
    @Composable
    fun SettingsCard(onNavigateToBlockedUsers: () -> Unit) { // Podesiti SettingsCard da prima novi argument
        Card(...) {
            // ...
            SettingsItem(Icons.Default.Block, "Blokirani korisnici", onClick = onNavigateToBlockedUsers) // DODATO
            // ...
        }
    }
}
*/