package com.example.bystudents4students.ui.meeting_details

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.ui.navigation.BottomBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeetingDetailsScreen(
    viewModel: DetailsViewModel = hiltViewModel(),
    navController: NavController,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Detalji sastanka",
                        style = MaterialTheme.typography.titleLarge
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
        val details = uiState.meetingDetails
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.error != null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Došlo je do greške: ${uiState.error}")
            }
        } else if (details != null) {
            DetailsContent(
                meeting = details,
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Nema dostupnih detalja o sastanku.")
            }
        }
    }
}

@Composable
fun DetailsContent(meeting: MeetingHistoryDetails, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Detalji sastanka",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))

                DetailRow(label = "Naziv:", value = meeting.title)
                DetailRow(label = "Tip aktivnosti:", value = meeting.type)
                DetailRow(label = "Predmet:", value = meeting.subject)
                DetailRow(label = "Preferirani pol:", value = meeting.gender)
                DetailRow(label = "Vreme:", value = "${meeting.date}, ${meeting.timeFrom} - ${meeting.timeTo}")
                DetailRow(label = "Lokacija:", value = meeting.location)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

    }
}

@Composable
fun DetailRow(label: String, value: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = value ?: "Nije specificirano",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewMeetingDetailsScreen() {
    DetailsContent(
        meeting = MeetingHistoryDetails(
            id = 1,
            title = "Projekat iz Matematike 2",
            subject = "Integralni račun",
            type = "Grupni rad",
            location = "Univerzitetska biblioteka",
            gender = "Bez preferencije",
            date = "12. maj 2023",
            timeFrom = "14:00",
            timeTo = "16:00"
        )
    )
}