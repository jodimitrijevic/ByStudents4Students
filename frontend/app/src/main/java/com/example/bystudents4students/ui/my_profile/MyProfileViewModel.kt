package com.example.bystudents4students.ui.my_profile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.data.model.*
import com.example.bystudents4students.data.repository.InterestRepository
import com.example.bystudents4students.data.repository.StudyProgramRepository
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

private var CURRENT_USER_ID: Int = -1

data class MyProfileUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,

    val userProfile: UserProfile? = null,

    val firstName: String = "",
    val lastName: String = "",
    val studyProgramId: Int? = null,
    val studyProgramName: String = "",
    val studyLevel: String = "",
    val studyYear: Int = 0,
    val gender: String = "",
    val selectedInterestIds: List<Int> = emptyList(),
    val selectedImageFile: File? = null,

    val allStudyPrograms: List<StudyProgram> = emptyList(),
    val allInterests: List<Interest> = emptyList(),

    val facultyName: String = "",
    val universityName: String = "",
)

@HiltViewModel
class MyProfileViewModel @Inject constructor(
    private val studyProgramRepository: StudyProgramRepository,
    private val interestRepository: InterestRepository,
    private val userRepository: UserRepository,
    private val tokenManager: TokenManager
) : ViewModel() {
    var currentUserId: Int = -1;

    private val _uiState = MutableStateFlow(MyProfileUiState())
    val uiState: StateFlow<MyProfileUiState> = _uiState

    init {
        initializeUserId()
        loadProfileAndLists()
    }

    private fun initializeUserId() {
        val savedUserId = tokenManager.getUserId()
        Log.d("ProfileViewModel", "ID uspešno postavljen: $savedUserId")
        if (savedUserId != -1) {
            this.currentUserId = savedUserId;
            CURRENT_USER_ID = savedUserId;
            Log.d("ProfileViewModel", "ID uspešno postavljen curr: ${this.currentUserId.toString()}")
            Log.d("ProfileViewModel", "ID uspešno postavljen CURR: $CURRENT_USER_ID")
        }
    }
    private fun loadProfileAndLists() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val profile = userRepository.getUserProfile(CURRENT_USER_ID)

                val programs = profile.facultyId?.let {
                    studyProgramRepository.getStudyProgramsByFaculty(it)
                } ?: emptyList()

                val interests = interestRepository.getAllInterests()

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        userProfile = profile,
                        firstName = profile.firstName ?: "",
                        lastName = profile.lastName ?: "",
                        studyProgramId = profile.studyProgramId,
                        studyProgramName = profile.studyProgramName ?: "",
                        studyLevel = profile.studyLevel ?: "",
                        studyYear = profile.studyYear ?: 0,
                        gender = profile.gender ?: "",
                        selectedInterestIds = profile.interestIds ?: emptyList(),
                        allStudyPrograms = programs,
                        allInterests = interests,
                        facultyName = profile.facultyName ?: "",
                        universityName = profile.universityName ?: ""
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Greška pri dohvatanju podataka: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun onFirstNameChange(name: String) {
        _uiState.update { it.copy(firstName = name) }
    }

    fun onLastNameChange(name: String) {
        _uiState.update { it.copy(lastName = name) }
    }

    fun onStudyProgramChange(program: StudyProgram) {
        _uiState.update {
            it.copy(
                studyProgramId = program.id,
                studyProgramName = program.name
            )
        }
    }

    fun onStudyLevelChange(level: String) {
        _uiState.update { it.copy(studyLevel = level) }
    }

    fun onStudyYearChange(year: Int) {
        _uiState.update { it.copy(studyYear = year) }
    }

    fun onGenderChange(gender: String) {
        _uiState.update { it.copy(gender = gender) }
    }

    fun onInterestToggle(id: Int) {
        _uiState.update { currentState ->
            val updatedList = if (currentState.selectedInterestIds.contains(id)) {
                currentState.selectedInterestIds - id
            } else {
                currentState.selectedInterestIds + id
            }
            currentState.copy(selectedInterestIds = updatedList)
        }
    }

    fun onImageSelected(file: File?) {
        _uiState.update { it.copy(selectedImageFile = file) }
    }

    fun saveProfile() {
        _uiState.update {
            it.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )
        }

        viewModelScope.launch {
            try {
                val state = _uiState.value

                val updateRequest = UserCreateRequest(
                    firstName = state.firstName,
                    lastName = state.lastName,
                    studyProgramId = state.studyProgramId,
                    studyLevel = state.studyLevel,
                    studyYear = state.studyYear,
                    gender = state.gender,
                    interestIds = state.selectedInterestIds
                )

                val response = userRepository.updateUserProfile(
                    CURRENT_USER_ID,
                    updateRequest,
                    state.selectedImageFile
                )

                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            successMessage = "Profil uspešno ažuriran!",
                            selectedImageFile = null
                        )
                    }
                    loadProfileAndLists()
                } else {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = "Greška pri čuvanju: ${response.code()}"
                        )
                    }
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = "Greška pri čuvanju profila: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}