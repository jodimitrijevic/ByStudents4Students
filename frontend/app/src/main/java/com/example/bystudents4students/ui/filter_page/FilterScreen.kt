@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.bystudents4students.ui.filter_page

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavController
import com.example.bystudents4students.ui.common.BottomBar
import com.example.bystudents4students.ui.my_profile.TogglableChip
import com.example.bystudents4students.ui.common.GenderSelector
import com.example.bystudents4students.ui.common.StatusSelector

@Composable
fun FilterScreen(
    navController: NavController,
    sharedFilterViewModel: SharedFilterViewModel,
    viewModel: FilterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Filteri pretrage",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                }
            )
        },
        bottomBar = {BottomBar(navController)}
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FilterCard(
                    title = "Grad studija ili Univerzitet",
                    icon = Icons.Default.LocationOn
                ) {

                    StudyLocationSegmentedButtons(
                        selected = uiState.studyLocationType,
                        onSelected = viewModel::selectStudyLocationType
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (uiState.studyLocationType == StudyLocationType.CITY) {
                        DropdownField(
                            label = "Grad studija",
                            items = uiState.allCities,
                            selectedItemId = uiState.selectedCityId,
                            itemId = { it.id },
                            itemLabel = { it.name },
                            onItemSelected = viewModel::selectCity
                        )
                    }

                    if (uiState.studyLocationType == StudyLocationType.UNIVERSITY) {
                        DropdownField(
                            label = "Univerzitet",
                            items = uiState.allUniversities,
                            selectedItemId = uiState.selectedUniversityId,
                            itemId = { it.id },
                            itemLabel = { it.name },
                            onItemSelected = viewModel::selectUniversity
                        )
                    }
                }

                FilterCard(
                    title = "Akademski podaci",
                    icon = Icons.Default.School
                ) {

                    DropdownField(
                        label = "Fakultet",
                        items = uiState.filteredFaculties,
                        selectedItemId = uiState.selectedFacultyId,
                        itemId = { it.id },
                        itemLabel = { it.name },
                        onItemSelected = {
                            viewModel.selectFaculty(it)
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    DropdownField(
                        label = "Nivo studija",
                        items = uiState.studyLevelOptions,
                        selectedItemId = uiState.selectedStudyLevel,
                        itemId = { it },
                        itemLabel = { it },
                        onItemSelected = viewModel::selectStudyLevel
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    DropdownField(
                        label = "Studijski program",
                        items = uiState.studyPrograms,
                        selectedItemId = uiState.selectedStudyProgramId,
                        itemId = { it.id },
                        itemLabel = { it.name },
                        enabled = uiState.selectedStudyLevel != null || uiState.selectedFacultyId != null,
                        onItemSelected = viewModel::selectStudyProgram
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    DropdownField(
                        label = "Godina studija",
                        items = uiState.studyYearOptions,
                        selectedItemId = uiState.selectedStudyYear,
                        itemId = { it },
                        itemLabel = { "$it. godina" },
                        enabled = uiState.selectedStudyLevel != null || uiState.selectedFacultyId != null,
                        onItemSelected = viewModel::selectStudyYear
                    )
                }

                FilterCard(title = "Interesovanja", icon = Icons.Default.Favorite) {
                    if (uiState.interests.isEmpty()) {
                        Text(
                            "Učitavanje interesa...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    uiState.interests.groupBy { it.interestCategoryName }
                        .forEach { (category, list) ->
                            Text(
                                text = category ?: "Ostalo",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                list.forEach { interest ->
                                    TogglableChip(
                                        text = interest.name,
                                        isSelected = uiState.selectedInterestIds.contains(interest.id),
                                        onClick = { viewModel.toggleInterest(interest.id) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                }

                FilterCard(title = "Pol", icon = Icons.Default.Person) {
                    GenderSelector(
                        selectedGender = uiState.selectedGender,
                        onGenderSelected = viewModel::selectGender
                    )
                }

                FilterCard(title = "Status aktivnosti", icon = Icons.Default.SignalCellularAlt) {
                    StatusSelector(
                        selectedStatus = uiState.selectedStatus,
                        onStatusSelected = viewModel::selectStatus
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
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text("Poništi sve", fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            val filters = viewModel.buildFilterRequest()
                            Log.d("FilterClick", "Primena filtera: $filters")
                            sharedFilterViewModel.applyFilters(filters)
                            navController.popBackStack()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(
                            text = "Primeni filtere",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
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
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            content()
        }
    }
}

@Composable
fun StudyLocationSegmentedButtons(
    selected: StudyLocationType,
    onSelected: (StudyLocationType) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(4.dp)
    ) {
        SegmentedButton(
            text = "Grad studija",
            selected = selected == StudyLocationType.CITY,
            onClick = { onSelected(StudyLocationType.CITY) },
            modifier = Modifier.weight(1f)
        )
        SegmentedButton(
            text = "Univerzitet",
            selected = selected == StudyLocationType.UNIVERSITY,
            onClick = { onSelected(StudyLocationType.UNIVERSITY) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SegmentedButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            color = if (selected)
                MaterialTheme.colorScheme.onPrimary
            else
                MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}