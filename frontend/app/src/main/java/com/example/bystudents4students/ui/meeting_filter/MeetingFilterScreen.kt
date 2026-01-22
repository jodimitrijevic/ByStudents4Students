@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.bystudents4students.ui.meeting_filter

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.bystudents4students.ui.common.BottomBar
import com.example.bystudents4students.ui.common.DatePickerBox
import com.example.bystudents4students.ui.common.TimePickerBox
import com.example.bystudents4students.ui.common.GenderSelector
import com.example.bystudents4students.ui.meeting_creation.UnifiedDropdownField
import com.example.bystudents4students.ui.common.ModeSelector
import com.example.bystudents4students.ui.common.GroupSizeSelector

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MeetingFilterScreen(
    navController: NavController,
    sharedMeetingFilterViewModel: SharedMeetingFilterViewModel,
    viewModel: MeetingFilterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = "Filteri pretrage", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                }
            )
        },
        bottomBar = {BottomBar(navController)}
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FilterCard(title = "Naziv sastanka", icon = Icons.Default.Search) {
                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = viewModel::setTitle,
                    placeholder = { Text("Unesite naziv...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            FilterCard(title = "Šta vas zanima?", icon = Icons.Default.Category) {
                UnifiedDropdownField(
                    label = "Tip aktivnosti",
                    options = uiState.activityTypes.map { it.name },
                    selectedOption = uiState.activityTypeName ?: "",
                    onSelect = { name -> viewModel.selectActivityType(uiState.activityTypes.find { it.name == name }) }
                )
            }

            if (uiState.activityTypeName in listOf("Učenje", "Projekat")) {
                FilterCard(title = "Detalji o predmetu", icon = Icons.Default.School) {
                    Text(
                        text = "Izaberite podatke redom kako bi se filtrirali dostupni predmeti.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    UnifiedDropdownField(
                        label = "Univerzitet",
                        options = uiState.universities.map { it.name },
                        selectedOption = uiState.selectedUniversity?.name ?: "",
                        isLoading = uiState.isLoadingUniversities,
                        onSelect = { name ->
                            viewModel.selectUniversity(uiState.universities.find { it.name == name })
                        }
                    )

                    UnifiedDropdownField(
                        label = "Fakultet",
                        options = uiState.faculties.map { it.name },
                        selectedOption = uiState.selectedFaculty?.name ?: "",
                        enabled = uiState.selectedUniversity != null,
                        isLoading = uiState.isLoadingFaculties,
                        onSelect = { name ->
                            viewModel.selectFaculty(uiState.faculties.find { it.name == name })
                        }
                    )

                    UnifiedDropdownField(
                        label = "Nivo studija",
                        options = uiState.studyLevels,
                        selectedOption = uiState.selectedStudyLevel ?: "",
                        enabled = uiState.selectedFaculty != null,
                        onSelect = viewModel::selectStudyLevel
                    )

                    UnifiedDropdownField(
                        label = "Studijski program",
                        options = uiState.studyPrograms.map { it.name },
                        selectedOption = uiState.selectedStudyProgram?.name ?: "",
                        enabled = uiState.selectedStudyLevel != null,
                        isLoading = uiState.isLoadingPrograms,
                        onSelect = { name ->
                            viewModel.selectStudyProgram(uiState.studyPrograms.find { it.name == name })
                        }
                    )

                    UnifiedDropdownField(
                        label = "Godina studija",
                        options = uiState.studyYears.map { it.toString() },
                        selectedOption = uiState.selectedStudyYear?.toString() ?: "",
                        enabled = uiState.selectedStudyProgram != null,
                        isLoading = uiState.isLoadingYears,
                        onSelect = { year ->
                            viewModel.selectStudyYear(year.toInt())
                        }
                    )

                    UnifiedDropdownField(
                        label = "Predmet",
                        options = uiState.subjects.map { it.name },
                        selectedOption = uiState.selectedSubject?.name ?: "",
                        enabled = uiState.selectedStudyYear != null,
                        isLoading = uiState.isLoadingSubjects,
                        onSelect = { name ->
                            viewModel.selectSubject(uiState.subjects.find { it.name == name })
                        }
                    )
                }
            }

            FilterCard(title = "Vreme održavanja", icon = Icons.Default.DateRange) {
                DatePickerBox(label = "Datum", date = uiState.date ?: "", onDateSelected = viewModel::setDate)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1f)) { TimePickerBox("Od", uiState.timeFrom ?: "", viewModel::setTimeFrom) }
                    Box(modifier = Modifier.weight(1f)) { TimePickerBox("Do", uiState.timeTo ?: "", viewModel::setTimeTo) }
                }
            }

            FilterCard(title = "Način održavanja i lokacija", icon = Icons.Default.Place) {
                Text("Način održavanja", style = MaterialTheme.typography.labelMedium)
                ModeSelector(
                    isOnline = uiState.isOnline,
                    onModeSelected = { viewModel.setIsOnline(it) }
                )

                if (uiState.isOnline == false) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = uiState.locationQuery,
                        onValueChange = viewModel::setLocationQuery,
                        label = { Text("Unesite lokaciju...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.LocationOn, null) }
                    )
                }
            }

            FilterCard(title = "Dodatni filteri", icon = Icons.Default.Tune) {
                Text("Preferirani pol učesnika", style = MaterialTheme.typography.labelMedium)
                GenderSelector(
                    selectedGender = uiState.gender,
                    onGenderSelected = { viewModel.setGender(it) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Veličina grupe", style = MaterialTheme.typography.labelMedium)
                GroupSizeSelector(
                    selectedSize = uiState.groupType,
                    onSizeSelected = { viewModel.setGroupType(it) }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.resetFilters() },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text("Poništi sve", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        val filters = viewModel.buildFilter()
                        Log.d("MeetingFilters", "Filters sent: $filters")
                        sharedMeetingFilterViewModel.applyFilters(filters)
                        navController.popBackStack()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = "Primeni filtere",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun FilterCard(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), androidx.compose.foundation.shape.CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(modifier = Modifier.height(20.dp))
            content()
        }
    }
}
