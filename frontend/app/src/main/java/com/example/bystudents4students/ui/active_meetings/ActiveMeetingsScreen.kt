package com.example.bystudents4students.ui.active_meetings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import com.example.bystudents4students.data.model.ActiveMeeting
import com.example.bystudents4students.ui.common.BottomBar
import com.example.bystudents4students.ui.common.getActivityIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveMeetingsScreen(
    viewModel: ActiveMeetingsViewModel = hiltViewModel(),
    navController: NavController,
    onNavigateBack: () -> Unit,
    onNavigateToDetails: (Int) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val meetings by viewModel.filteredMeetings.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Aktivni sastanci", style = MaterialTheme.typography.titleLarge) },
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
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            MeetingTypeSelector(
                selectedType = uiState.selectedType,
                onTypeSelected = viewModel::onTypeSelected
            )

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.error != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Došlo je do greške: ${uiState.error}")
                }
            } else if (meetings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        "Nema aktivnih ${if (uiState.selectedType == MeetingType.PRIVATE) "privatnih" else "javnih"} sastanaka.",
                        color = Color.Gray
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    meetings.forEach { meeting ->
                        ActiveMeetingItem(
                            meeting = meeting,
                            onClick = { onNavigateToDetails(meeting.id) },
                            currentUserId = viewModel.currentUserId
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MeetingTypeSelector(selectedType: MeetingType, onTypeSelected: (MeetingType) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TypeButton(
            label = "Privatni sastanak",
            isSelected = selectedType == MeetingType.PRIVATE,
            onClick = { onTypeSelected(MeetingType.PRIVATE) },
            modifier = Modifier.weight(1f)
        )
        TypeButton(
            label = "Javni sastanak",
            isSelected = selectedType == MeetingType.PUBLIC,
            onClick = { onTypeSelected(MeetingType.PUBLIC) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun TypeButton(label: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.5f),
            contentColor = if (isSelected) Color.White else Color.Black
        ),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ActiveMeetingItem(
    meeting: ActiveMeeting,
    onClick: () -> Unit,
    currentUserId: Int
) {
    val admin = meeting.admin

    Surface(
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val icon = getActivityIcon(meeting.activityTypeName)

                Icon(
                    imageVector = icon,
                    contentDescription = "Tip aktivnosti",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = meeting.title.ifEmpty { meeting.subjectName ?: "Nema naziva" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tip aktivnosti: ${meeting.activityTypeName ?: "Nepoznat"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (!meeting.subjectName.isNullOrEmpty()) {
                        Text(
                            text = "Predmet: ${meeting.subjectName}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                if (meeting.userId == currentUserId) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Admin sastanka",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (admin != null) {
                Text(
                    text = "Admin sastanka:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AdminProfileImage(imageUrl = admin.imageUrl)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${admin.firstName.orEmpty()} ${admin.lastName.orEmpty()}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        if (!admin.universityName.isNullOrEmpty()) {
                            Text(
                                text = admin.universityName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!admin.facultyName.isNullOrEmpty()) {
                            Text(
                                text = admin.facultyName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminProfileImage(imageUrl: String?) {
    val baseUrl = "http://10.0.2.2:5049"
    val profileImageUrl = when {
        imageUrl.isNullOrBlank() -> null
        imageUrl.startsWith("http") -> imageUrl
        else -> baseUrl + imageUrl
    }

    val painter = rememberAsyncImagePainter(model = profileImageUrl)

    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center
    ) {
        if (profileImageUrl == null || painter.state is AsyncImagePainter.State.Error) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Default admin icon",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(48.dp)
            )
        } else {
            AsyncImage(
                model = profileImageUrl,
                contentDescription = "Admin profilna slika",
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
    }
}