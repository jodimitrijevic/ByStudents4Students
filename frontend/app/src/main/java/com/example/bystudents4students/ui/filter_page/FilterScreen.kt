@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.bystudents4students.ui.filter

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bystudents4students.data.model.FilterRequest
import com.example.bystudents4students.ui.filter_page.DropdownField
import com.example.bystudents4students.ui.filter_page.DropdownSimple
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

@Composable
fun FilterScreen(
    onApplyFilters: (FilterRequest) -> Unit,
    onBack: () -> Unit,
    viewModel: FilterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Filter") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Nazad"
                        )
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

            DropdownField(
                label = "Grad",
                items = uiState.cities,
                selectedItemId = uiState.selectedCityId,
                itemId = { it.id },
                itemLabel = { it.name },
                onItemSelected = viewModel::selectCity
            )

            DropdownField(
                label = "Univerzitet",
                items = uiState.universities,
                selectedItemId = uiState.selectedUniversityId,
                itemId = { it.id },
                itemLabel = { it.name },
                enabled = uiState.selectedCityId != null,
                onItemSelected = viewModel::selectUniversity
            )

            DropdownField(
                label = "Fakultet",
                items = uiState.faculties,
                selectedItemId = uiState.selectedFacultyId,
                itemId = { it.id },
                itemLabel = { it.name },
                enabled = uiState.selectedUniversityId != null,
                onItemSelected = viewModel::selectFaculty
            )

            DropdownField(
                label = "Studijski program",
                items = uiState.studyPrograms,
                selectedItemId = uiState.selectedStudyProgramId,
                itemId = { it.id },
                itemLabel = { it.name },
                onItemSelected = viewModel::selectStudyProgram
            )

            DropdownSimple(
                label = "Nivo studija",
                options = listOf("BSc", "MSc", "IMAS"),
                selected = uiState.selectedStudyLevel,
                onSelected = viewModel::selectStudyLevel
            )

            DropdownSimple(
                label = "Godina studija",
                options = (1..6).map { it.toString() },
                selected = uiState.selectedStudyYear?.toString(),
                onSelected = { viewModel.selectStudyYear(it?.toInt()) }
            )

            DropdownSimple(
                label = "Pol",
                options = listOf("Muški", "Ženski"),
                selected = uiState.selectedGender,
                onSelected = viewModel::selectGender
            )

            DropdownField(
                label = "Tip aktivnosti",
                items = uiState.interests,
                selectedItemId = uiState.selectedActivityTypeId,
                itemId = { it.id },
                itemLabel = { it.name },
                onItemSelected = viewModel::selectActivityType
            )

            DropdownField(
                label = "Predmet",
                items = uiState.subjects,
                selectedItemId = uiState.selectedSubjectId,
                itemId = { it.id },
                itemLabel = { it.name },
                onItemSelected = viewModel::selectSubject
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    viewModel.applyFilters(onApplyFilters)
                }
            ) {
                Text("Primeni filtere")
            }
        }
    }
}
