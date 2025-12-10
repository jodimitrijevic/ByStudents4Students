// Fajl: com.example.bystudents4students.ui.my_profile/MyProfileViewModel.kt

package com.example.bystudents4students.ui.my_profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.*
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// Placeholder za ID trenutnog korisnika - ovo bi trebalo da dolazi iz nekog AuthService-a
private const val CURRENT_USER_ID = 7

data class MyProfileUiState(
    // Stanje učitavanja
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,

    // Podaci za prikaz (Inicijalno popunjeni)
    val userProfile: UserProfile? = null,

    // Polja za uređivanje
    val firstName: String = "",
    val lastName: String = "",
    val studyProgramId: Int = 0,
    val studyProgramName: String = "",
    val studyLevel: String = "",
    val studyYear: Int = 0,
    val gender: String = "",
    val selectedInterestIds: List<Int> = emptyList(),

    // Liste za Dropdown/Checkboxes
    val allStudyPrograms: List<StudyProgram> = emptyList(),
    val allInterests: List<Interest> = emptyList(),

    // Fiksni podaci (Ne menjaju se na ovom ekranu)
    val facultyName: String = "",
    val universityName: String = "",
)

@HiltViewModel
class MyProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyProfileUiState())
    val uiState: StateFlow<MyProfileUiState> = _uiState

    // Inicijalizacija: Dohvati sve potrebne podatke
    init {
        loadProfileAndLists()
    }

    private fun loadProfileAndLists() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                // 1. Dohvati korisnički profil
                val profile = userRepository.getUserProfile(CURRENT_USER_ID)

                // 2. Dohvati Smerove (pretpostavljamo da ID Fakulteta dolazi iz profila)
                val programs = profile.facultyId?.let { userRepository.getStudyProgramsByFaculty(it) } ?: emptyList()

                // 3. Dohvati sve interese
                val interests = userRepository.getAllInterests()

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        userProfile = profile,
                        firstName = profile.firstName ?: "",
                        lastName = profile.lastName ?: "",
                        studyProgramId = profile.studyProgramId ?: 0,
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
                _uiState.update { it.copy(isLoading = false, errorMessage = "Greška pri dohvatanju podataka: ${e.localizedMessage}") }
            }
        }
    }

    // Funckije za ažuriranje UI State
    fun onFirstNameChange(name: String) { _uiState.update { it.copy(firstName = name) } }
    fun onLastNameChange(name: String) { _uiState.update { it.copy(lastName = name) } }
    fun onStudyProgramChange(program: StudyProgram) {
        _uiState.update { it.copy(studyProgramId = program.id, studyProgramName = program.name) }
    }
    fun onStudyLevelChange(level: String) { _uiState.update { it.copy(studyLevel = level) } }
    fun onStudyYearChange(year: Int) { _uiState.update { it.copy(studyYear = year) } }
    fun onGenderChange(gender: String) { _uiState.update { it.copy(gender = gender) } }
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

    // Glavna funkcija za čuvanje profila
    fun saveProfile() {
        _uiState.update { it.copy(isSaving = true, errorMessage = null, successMessage = null) }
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

                userRepository.updateUserProfile(CURRENT_USER_ID, updateRequest)
                _uiState.update { it.copy(
                    isSaving = false,
                    successMessage = "Profil uspešno ažuriran!"
                ) }
                // Opcionalno: ponovo učitaj podatke da se UI osveži
                // loadProfileAndLists()

            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = "Greška pri čuvanju profila: ${e.localizedMessage}") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}