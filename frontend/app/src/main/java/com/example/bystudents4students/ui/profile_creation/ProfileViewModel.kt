package com.example.bystudents4students.ui.profile_creation

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.bystudents4students.data.model.InterestCategory
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.UserCreateRequest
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

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val studyProgramRepository: StudyProgramRepository,
    private val interestRepository: InterestRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState

    private val allGenders = listOf("Muški", "Ženski", "Drugo")

    var profileImageUri by mutableStateOf<Uri?>(null)
        private set

    val filteredPrograms: List<StudyProgram>
        get() = uiState.value.studyPrograms.filter { it.studyLevel == uiState.value.studyLevel }

    val filteredYearsOfStudy: List<Int>
        get() {
            val selectedProgram = uiState.value.studyPrograms.find { it.id == uiState.value.selectedStudyProgramId }
            return if (selectedProgram != null) {
                (1..selectedProgram.duration).toList()
            } else {
                emptyList()
            }
        }

    fun loadData(facultyId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val programs = studyProgramRepository.getStudyProgramsByFaculty(facultyId)
                val studyLevels = programs.map { it.studyLevel }.distinct()
                Log.d("facID", "$facultyId")

                _uiState.update {
                    it.copy(
                        genders = allGenders,
                        studyLevels = studyLevels,
                        studyPrograms = programs,
                        yearsOfStudyOptions = emptyList()
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Greška pri učitavanju programa: ${e.localizedMessage}") }
            }

            try {
                val interests = interestRepository.getAllInterests()

                val categories = interests
                    .groupBy { it.interestCategoryId }
                    .map { (interestCategoryId, interestList) ->
                        InterestCategory(
                            id = interestCategoryId,
                            name = interestList.firstOrNull()?.interestCategoryName ?: "Nepoznata kategorija",
                            interests = interestList
                        )
                    }

                _uiState.update {
                    it.copy(interestCategories = categories)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Greška pri učitavanju interesovanja: ${e.localizedMessage}") }
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun setFirstName(name: String) {
        _uiState.update {
            it.copy(
                firstName = name,
                isFormValid = validateForm(it.copy(firstName = name))
            )
        }
    }

    fun setLastName(name: String) {
        _uiState.update {
            it.copy(
                lastName = name,
                isFormValid = validateForm(it.copy(lastName = name))
            )
        }
    }

    fun setStudyLevel(level: String) {
        _uiState.update {
            it.copy(
                studyLevel = level,
                selectedStudyProgramId = 0,
                yearOfStudy = 0,
                isFormValid = validateForm(it.copy(studyLevel = level, selectedStudyProgramId = 0, yearOfStudy = 0))
            )
        }
    }

    fun setYearOfStudy(year: Int) {
        _uiState.update {
            it.copy(
                yearOfStudy = year,
                isFormValid = validateForm(it.copy(yearOfStudy = year))
            )
        }
    }

    fun setGender(gender: String) {
        _uiState.update {
            it.copy(
                gender = gender,
                isFormValid = validateForm(it.copy(gender = gender))
            )
        }
    }

    fun setStudyProgram(programId: Int) {
        _uiState.update {
            it.copy(
                selectedStudyProgramId = programId,
                isFormValid = validateForm(it.copy(selectedStudyProgramId = programId))
            )
        }
    }

    fun toggleInterest(id: Int) {
        _uiState.update {
            val updated = if (it.selectedInterestIds.contains(id))
                it.selectedInterestIds - id
            else
                it.selectedInterestIds + id

            it.copy(
                selectedInterestIds = updated,
                isFormValid = validateForm(it.copy(selectedInterestIds = updated))
            )
        }
    }

    fun getNameErrorMessage(name: String): String? {
        return when {
            name.isEmpty() -> null
            name.length < 2 -> "Mora imati najmanje 2 karaktera"
            !name[0].isUpperCase() -> "Prvo slovo mora biti veliko"
            name.drop(1).any { !it.isLowerCase() } -> "Ostala slova moraju biti mala"
            else -> null
        }
    }

    private fun validateForm(state: ProfileUiState): Boolean {
        val isFirstNameValid = isNameValid(state.firstName)
        val isLastNameValid = isNameValid(state.lastName)

        return isFirstNameValid &&
                isLastNameValid &&
                state.selectedStudyProgramId != 0 &&
                state.studyLevel.isNotBlank() &&
                state.yearOfStudy > 0
    }

    private fun isNameValid(name: String): Boolean {
        if (name.length < 2) return false
        if (!name[0].isUpperCase()) return false
        if (name.drop(1).any { !it.isLowerCase() }) return false
        return true
    }

    fun gatherProfileData(): UserCreateRequest {
        val state = uiState.value
        return UserCreateRequest(
            firstName = state.firstName,
            lastName = state.lastName,
            studyProgramId = state.selectedStudyProgramId,
            studyYear = state.yearOfStudy,
            studyLevel = state.studyLevel,
            gender = state.gender,
            interestIds = state.selectedInterestIds.toList()
        )
    }

    fun setProfileImage(uri: Uri?) {
        _uiState.update { it.copy(profileImageUri = uri) }
    }

    private fun uriToFile(uri: Uri, context: Context): File {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Ne može da se otvori URI")
        val tempFile = File.createTempFile("profile_image", ".jpg", context.cacheDir)
        tempFile.outputStream().use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        return tempFile
    }

    fun submitProfile(userId: Int, context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val imageFile = uiState.value.profileImageUri?.let { uriToFile(it, context) }
                val request = gatherProfileData()

                val response = userRepository.updateUserProfile(userId, request, imageFile)
                if (response.isSuccessful) {
                    _uiState.update { it.copy(isSubmitted = true, isLoading = false) }
                } else {
                    val errorBody = response.errorBody()?.string()
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Greška: ${response.code()} ${response.message()} - $errorBody") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage ?: "Nepoznata greška") }
            }
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}