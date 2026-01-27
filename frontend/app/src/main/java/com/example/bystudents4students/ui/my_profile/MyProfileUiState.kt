package com.example.bystudents4students.ui.my_profile

import com.example.bystudents4students.data.model.*
import java.io.File

data class MyProfileUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,

    val userProfile: UserProfile? = null,

    val firstName: String = "",
    val lastName: String = "",
    val gender: String = "",
    val selectedImageFile: File? = null,

    val facultyName: String = "",
    val universityName: String = "",
    val facultyId: Int? = null,

    val genders: List<String> = listOf("Muški", "Ženski", "Drugo"),

    // Study Programs
    val allStudyPrograms: List<StudyProgram> = emptyList(),
    val selectedStudyProgram: StudyProgram? = null,
    val isLoadingPrograms: Boolean = false,

    // Study Levels
    val studyLevels: List<String> = emptyList(),
    val selectedStudyLevel: String? = null,

    // Study Years
    val studyYears: List<Int> = emptyList(),
    val selectedStudyYear: Int? = null,
    val isLoadingYears: Boolean = false,

    // Interests grouped by category
    val interestCategories: Map<String, List<Interest>> = emptyMap(),
    val selectedInterestIds: List<Int> = emptyList(),

    // Validation errors
    val firstNameError: String? = null,
    val lastNameError: String? = null,

    val userStatus: String = "Nedostupan",
    val availableStatuses: List<String> = listOf(
        "Dostupan za učenje",
        "Dostupan za kafu/druženje",
        "Nedostupan"
    ),
    val isValidatingImage: Boolean = false,
    val imageValidationError: String? = null,
    val hasValidImage: Boolean = true,  // Novi flag - default true ako nema nove slike
    val interestsError: String? = null
)