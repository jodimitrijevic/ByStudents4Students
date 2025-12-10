package com.example.bystudents4students.ui.profile_creation

import android.net.Uri
import com.example.bystudents4students.data.model.InterestCategory
import com.example.bystudents4students.data.model.StudyProgram

data class ProfileUiState(
    val firstName: String = "",
    val lastName: String = "",
    val gender: String = "",
    val studyLevel: String = "",
    val yearOfStudy: Int = 0,
    val selectedStudyProgramId: Int = 0,

    val studyLevels: List<String> = emptyList(),
    val yearsOfStudyOptions: List<Int> = emptyList(),
    val genders: List<String> = emptyList(),

    val interestCategories: List<InterestCategory> = emptyList(),
    val selectedInterestIds: Set<Int> = emptySet(),
    val studyPrograms: List<StudyProgram> = emptyList(),

    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isFormValid: Boolean = false,
    val isSubmitted: Boolean = false,

    val profileImageUri: Uri? = null,
)