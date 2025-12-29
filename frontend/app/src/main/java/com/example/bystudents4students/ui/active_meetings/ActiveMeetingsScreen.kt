// ActiveMeetingsScreen.kt
package com.example.bystudents4students.ui.active_meetings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.bystudents4students.data.model.ActiveMeeting
import com.example.bystudents4students.ui.common.BottomBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveMeetingsScreen(
    viewModel: ActiveMeetingsViewModel = hiltViewModel(),
    navController: NavController,
    onNavigateBack: () -> Unit,
    onNavigateToDetails: (Int) -> Unit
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
                Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopCenter) {
                    Text("Nema aktivnih ${if (uiState.selectedType == MeetingType.PRIVATE) "privatnih" else "javnih"} sastanaka.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(meetings) { meeting ->
                        ActiveMeetingItem(meeting, onNavigateToDetails = { meetingId ->
                            navController.navigate("active_meeting_details/$meetingId")
                        })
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
fun ActiveMeetingItem(meeting: ActiveMeeting, onNavigateToDetails: (Int) -> Unit) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateToDetails(meeting.id) }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val icon = if (meeting.type.equals("Privatni sastanak", ignoreCase = true)) Icons.Default.Person else Icons.Default.Group
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = meeting.title.ifEmpty { meeting.subject ?: "Nema naziva" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}