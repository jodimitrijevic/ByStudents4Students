@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.bystudents4students.ui.meeting_filter

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.bystudents4students.data.model.RecommendedMeetingFilter
import com.example.bystudents4students.ui.common.DatePickerBox
import com.example.bystudents4students.ui.filter_page.DropdownSimple
import com.example.bystudents4students.ui.filter_page.DropdownField
import com.example.bystudents4students.ui.meeting_filter.SharedMeetingFilterViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MeetingFilterScreen(
    navController: NavController,
    sharedMeetingFilterViewModel: SharedMeetingFilterViewModel,
    viewModel: MeetingFilterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Filter sastanaka") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {

            DropdownSimple(
                label = "Tip sastanka",
                options = listOf("Učenje", "Projekat","Druženje","Sportska Aktivnost","Kafa","Bioskop"),
                selected = uiState.type ?: "",
                onSelected = viewModel::setType
            )

            OutlinedTextField(
                value = uiState.subject ?: "",
                onValueChange = viewModel::setSubject,
                label = { Text("Predmet") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.location ?: "",
                onValueChange = viewModel::setLocation,
                label = { Text("Lokacija") },
                modifier = Modifier.fillMaxWidth()
            )

            DatePickerBox(
                label = "Datum od",
                date = uiState.dateFrom ?: "",
                onDateSelected = viewModel::setDateFrom,
                placeholderText = "Odaberite datum"
            )

            DatePickerBox(
                label = "Datum do",
                date = uiState.dateTo ?: "",
                onDateSelected = viewModel::setDateTo,
                placeholderText = "Odaberite datum"
            )

            OutlinedTextField(
                value = uiState.minParticipants?.toString() ?: "",
                onValueChange = { value ->
                    viewModel.setMinParticipants(value.toIntOrNull())
                },
                label = { Text("Min učesnika") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.maxParticipants?.toString() ?: "",
                onValueChange = { value ->
                    viewModel.setMaxParticipants(value.toIntOrNull())
                },
                label = { Text("Max učesnika") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val filters = viewModel.buildFilter()
                    sharedMeetingFilterViewModel.applyFilters(filters)
                    navController.popBackStack()
                }
            ) {
                Text("Primeni filtere")
            }
        }
    }
}
