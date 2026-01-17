package com.example.bystudents4students.ui.profile_creation

import android.net.Uri
import com.example.bystudents4students.data.model.InterestCategory
import com.example.bystudents4students.data.model.StudyProgram

data class ProfileUiState(
    val firstName: String = "",
    val lastName: String = "",
    val studyLevel: String = "",
    val selectedStudyProgramId: Int = 0,
    val yearOfStudy: Int = 0,
    val gender: String = "",
    val genders: List<String> = emptyList(),
    val studyLevels: List<String> = emptyList(),
    val studyPrograms: List<StudyProgram> = emptyList(),
    val yearsOfStudyOptions: List<Int> = emptyList(),
    val interestCategories: List<InterestCategory> = emptyList(),
    val selectedInterestIds: Set<Int> = emptySet(),
    val profileImageUri: Uri? = null,

    val firstNameError: String? = null,
    val lastNameError: String? = null,
    val profileImageError: String? = null,

    val generalErrorMessage: String? = null,

    val isFormValid: Boolean = false,
    val isLoading: Boolean = false,
    val isSubmitted: Boolean = false,

    val userStatus: String = "Odaberite status aktivnosti",
    val availableStatuses: List<String> = listOf(
        "Dostupan za učenje",
        "Dostupan za kafu/druženje",
        "Nedostupan"
    ),
    val hasSubmittedAttempt: Boolean = false,
    val successMessage: String? = null,

    val isValidatingImage: Boolean = false,
    val imageValidationError: String? = null
)