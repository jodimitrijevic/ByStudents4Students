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
    val profileImageTouched: Boolean = false,

    val firstNameError: String? = null,
    val lastNameError: String? = null,
    val profileImageError: String? = null,

    val generalErrorMessage: String? = null,

    val isFormValid: Boolean = false,
    val isLoading: Boolean = false,
    val isSubmitted: Boolean = false
)