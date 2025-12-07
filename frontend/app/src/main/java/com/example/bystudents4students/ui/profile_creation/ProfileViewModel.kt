package com.example.bystudents4students.ui.profile_creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.InterestCategory
import com.example.bystudents4students.data.model.UserCreateRequest
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState

    private val allGenders = listOf("Muški", "Ženski", "Drugo")
    private val allStudyLevels = listOf("Osnovne akademske studije", "Master studije")
    private val allYears = listOf(1, 2, 3, 4)


    fun loadData(facultyId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                _uiState.update {
                    it.copy(
                        genders = allGenders,
                        studyLevels = allStudyLevels,
                        yearsOfStudyOptions = allYears
                    )
                }

                val programs = userRepository.getStudyProgramsByFaculty(facultyId)
                val interests = userRepository.getAllInterests()

                val categories = interests
                    .groupBy { it.categoryId }
                    .map() { (categoryId, interestList) ->
                        InterestCategory(
                            id = categoryId,
                            name = interestList.first().categoryName,
                            interests = interestList
                        )
                    }

                _uiState.update{
                    it.copy(
                        studyPrograms = programs,
                        interestCategories = categories,
                        isLoading = false
                    )
                }
            } catch (e: Exception){
                _uiState.update { it.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage
                ) }
            }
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
                isFormValid = validateForm(it.copy(studyLevel = level))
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

    private fun validateForm(state: ProfileUiState): Boolean {
        return state.firstName.isNotBlank() &&
                state.lastName.isNotBlank() &&
                state.selectedStudyProgramId != 0 &&
                state.studyLevel.isNotBlank() &&
                state.yearOfStudy > 0
    }

    fun submitProfile(userId: Int, request: UserCreateRequest) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                userRepository.updateUserProfile(userId, request)
                _uiState.update { it.copy(isSubmitted = true, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage) }
            }
        }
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
}