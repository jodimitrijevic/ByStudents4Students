package com.example.bystudents4students.ui.filter

import com.example.bystudents4students.data.model.*

data class FilterUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,

    val cities: List<City> = emptyList(),
    val universities: List<University> = emptyList(),
    val faculties: List<Faculty> = emptyList(),
    val studyPrograms: List<StudyProgram> = emptyList(),
    val subjects: List<Subject> = emptyList(),
    val interests: List<Interest> = emptyList(),

    val selectedCityId: Int? = null,
    val selectedUniversityId: Int? = null,
    val selectedFacultyId: Int? = null,
    val selectedStudyProgramId: Int? = null,
    val selectedStudyLevel: String? = null,
    val selectedStudyYear: Int? = null,
    val selectedGender: String? = null,
    val selectedActivityTypeId: Int? = null,
    val selectedSubjectId: Int? = null
)
