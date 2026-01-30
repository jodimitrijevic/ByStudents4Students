package com.example.bystudents4students.ui.filter_page

import com.example.bystudents4students.data.model.*

data class FilterUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,

    val allCities: List<City> = emptyList(),
    val allUniversities: List<University> = emptyList(),
    val allFaculties: List<Faculty> = emptyList(),
    val interests: List<Interest> = emptyList(),

    val filteredFaculties: List<Faculty> = emptyList(),
    val studyPrograms: List<StudyProgram> = emptyList(),

    val studyLevelOptions: List<String> = listOf("BSc", "MSc", "IMAS"),
    val studyYearOptions: List<Int> = emptyList(),
    val statusOptions: List<String> = listOf(
        "Dostupan za učenje",
        "Dostupan za kafu/druženje",
        "Nedostupan"
    ),
    val studyLocationType: StudyLocationType = StudyLocationType.CITY,

    val selectedCityId: Int? = null,
    val selectedUniversityId: Int? = null,
    val selectedFacultyId: Int? = null,
    val selectedStudyProgramId: Int? = null,
    val selectedStudyLevel: String? = null,
    val selectedStudyYear: Int? = null,
    val selectedGender: String? = null,
    val selectedInterestIds: Set<Int> = emptySet(),
    val selectedStatus: String? = null
)

enum class StudyLocationType {
    CITY,
    UNIVERSITY
}