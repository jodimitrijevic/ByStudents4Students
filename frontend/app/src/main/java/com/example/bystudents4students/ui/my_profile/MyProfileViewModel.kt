package com.example.bystudents4students.ui.my_profile

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.CompleteImageValidator
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.data.model.*
import com.example.bystudents4students.data.repository.ChatRepository
import com.example.bystudents4students.data.repository.InterestRepository
import com.example.bystudents4students.data.repository.StudyProgramRepository
import com.example.bystudents4students.data.repository.SubjectRepository
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

@HiltViewModel
class MyProfileViewModel @Inject constructor(
    private val studyProgramRepository: StudyProgramRepository,
    private val interestRepository: InterestRepository,
    private val userRepository: UserRepository,
    private val subjectRepository: SubjectRepository,
    private val tokenManager: TokenManager,
    private val chatRepository: ChatRepository,
) : ViewModel() {

    var currentUserId: Int = -1

    private val _uiState = MutableStateFlow(MyProfileUiState())
    val uiState: StateFlow<MyProfileUiState> = _uiState

    private lateinit var imageValidator: CompleteImageValidator

    init {
        initializeUserId()
        loadProfileAndData()
    }

    fun initializeImageValidator(context: Context) {
        imageValidator = CompleteImageValidator(context)
    }

    private fun initializeUserId() {
        val savedUserId = tokenManager.getUserId()
        if (savedUserId != -1) {
            currentUserId = savedUserId
            Log.d("ProfileViewModel", "ID uspešno postavljen: $savedUserId")
        }
    }

    private fun loadProfileAndData() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val profile = userRepository.getUserProfile(currentUserId)

                val allInterests = interestRepository.getAllInterests()
                val interestsByCategory = allInterests.groupBy { it.interestCategoryName }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        userProfile = profile,
                        firstName = profile.firstName ?: "",
                        lastName = profile.lastName ?: "",
                        gender = profile.gender ?: "",
                        facultyName = profile.facultyName ?: "",
                        universityName = profile.universityName ?: "",
                        facultyId = profile.facultyId,
                        selectedInterestIds = profile.interestIds ?: emptyList(),
                        interestCategories = interestsByCategory,
                        userStatus = profile.status ?: "Nedostupan"
                    )
                }

                profile.facultyId?.let { facultyId ->
                    loadStudyProgramsAndLevels(facultyId)

                    val selectedProgram = profile.studyProgramId?.let { programId ->
                        studyProgramRepository.getStudyProgramsByFaculty(facultyId)
                            .find { it.id == programId }
                    }

                    _uiState.update {
                        it.copy(
                            selectedStudyProgram = selectedProgram,
                            selectedStudyLevel = profile.studyLevel,
                            selectedStudyYear = profile.studyYear
                        )
                    }

                    selectedProgram?.id?.let { programId ->
                        loadStudyYears(programId)
                    }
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

    private suspend fun loadStudyProgramsAndLevels(facultyId: Int) {
        _uiState.update { it.copy(isLoadingPrograms = true) }

        try {
            val programs = studyProgramRepository.getStudyProgramsByFaculty(facultyId)
            val levels = studyProgramRepository.getStudyLevelsByFaculty(facultyId)

            _uiState.update {
                it.copy(
                    allStudyPrograms = programs,
                    studyLevels = levels,
                    isLoadingPrograms = false
                )
            }
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    isLoadingPrograms = false,
                    errorMessage = "Greška pri učitavanju studijskih programa"
                )
            }
        }
    }

    private fun loadStudyYears(programId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingYears = true) }

            try {
                val years = subjectRepository.getStudyYearsByProgram(programId)

                _uiState.update {
                    it.copy(
                        studyYears = years,
                        isLoadingYears = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingYears = false,
                        errorMessage = "Greška pri učitavanju godina studija"
                    )
                }
            }
        }
    }

    fun onFirstNameChange(name: String) {
        val error = validateName(name)
        _uiState.update {
            it.copy(
                firstName = name,
                firstNameError = error
            )
        }
    }

    fun onLastNameChange(name: String) {
        val error = validateName(name)
        _uiState.update {
            it.copy(
                lastName = name,
                lastNameError = error
            )
        }
    }

    private fun validateName(name: String): String? {
        if (name.isEmpty()) return "Polje je obavezno"
        if (name.length < 2) return "Mora imati najmanje 2 karaktera"
        if (!name[0].isUpperCase()) return "Prvo slovo mora biti veliko"
        if (name.drop(1).any { !it.isLowerCase() && !it.isWhitespace() }) {
            return "Ostala slova moraju biti mala"
        }
        return null
    }

    fun onGenderChange(gender: String) {
        _uiState.update { it.copy(gender = gender) }
    }

    fun onStudyLevelChange(level: String) {
        val facultyId = _uiState.value.facultyId ?: return

        _uiState.update {
            it.copy(
                selectedStudyLevel = level,
                selectedStudyProgram = null,
                selectedStudyYear = null,
                studyYears = emptyList()
            )
        }

        loadStudyProgramsByLevel(facultyId, level)
    }

    private fun loadStudyProgramsByLevel(facultyId: Int, level: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPrograms = true) }

            try {
                val programs = studyProgramRepository.getStudyProgramsByFacultyAndLevel(facultyId, level)

                _uiState.update {
                    it.copy(
                        allStudyPrograms = programs,
                        isLoadingPrograms = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingPrograms = false,
                        errorMessage = "Greška pri učitavanju studijskih programa"
                    )
                }
            }
        }
    }

    fun onStudyProgramChange(program: StudyProgram) {
        _uiState.update {
            it.copy(
                selectedStudyProgram = program,
                selectedStudyYear = null,
                studyYears = emptyList()
            )
        }

        loadStudyYears(program.id)
    }

    fun onStudyYearChange(year: Int) {
        _uiState.update { it.copy(selectedStudyYear = year) }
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

    fun onImageSelectedWithValidation(file: File?, context: Context) {
        if (file == null) {
            onImageSelected(null)
            _uiState.update {
                it.copy(
                    hasValidImage = true,
                    imageValidationError = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isValidatingImage = true,
                    hasValidImage = false
                )
            }

            val uri = Uri.fromFile(file)
            val result = imageValidator.validateProfileImage(uri)

            if (result.isValid) {
                _uiState.update {
                    it.copy(
                        selectedImageFile = file,
                        isValidatingImage = false,
                        imageValidationError = null,
                        hasValidImage = true
                    )
                }
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Slika je uspešno postavljena", Toast.LENGTH_SHORT).show()
                }
            } else {
                _uiState.update {
                    it.copy(
                        selectedImageFile = null,
                        isValidatingImage = false,
                        imageValidationError = result.errorMessage,
                        hasValidImage = false
                    )
                }
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, result.errorMessage ?: "Nevalidna slika", Toast.LENGTH_LONG).show()
                }
            }
        }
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

                // Validation
                if (state.firstNameError != null) {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = "Ime nije validno: ${state.firstNameError}"
                        )
                    }
                    return@launch
                }

                if (state.lastNameError != null) {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = "Prezime nije validno: ${state.lastNameError}"
                        )
                    }
                    return@launch
                }

                if (state.firstName.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = "Unesite ime"
                        )
                    }
                    return@launch
                }

                if (state.lastName.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = "Unesite prezime"
                        )
                    }
                    return@launch
                }

                if (state.selectedStudyLevel == null) {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = "Izaberite nivo studija"
                        )
                    }
                    return@launch
                }

                if (state.selectedStudyYear == null) {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = "Izaberite godinu studija"
                        )
                    }
                    return@launch
                }

                if (state.gender.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = "Izaberite pol"
                        )
                    }
                    return@launch
                }

                if (state.selectedInterestIds.isEmpty()) {
                    _uiState.update { it.copy(
                        isSaving = false,
                        errorMessage = "Morate izabrati barem jedno interesovanje.",
                        interestsError = "Obavezno polje, morate izabrati barem jedno interesovanje."
                    ) }
                    return@launch
                }

                val updateRequest = UserCreateRequest(
                    firstName = state.firstName,
                    lastName = state.lastName,
                    studyProgramId = state.selectedStudyProgram?.id,
                    studyLevel = state.selectedStudyLevel,
                    studyYear = state.selectedStudyYear,
                    gender = state.gender,
                    interestIds = state.selectedInterestIds,
                    status = state.userStatus
                )

                val response = userRepository.updateUserProfile(
                    currentUserId,
                    updateRequest,
                    state.selectedImageFile
                )

                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            successMessage = "Profil uspešno ažuriran!",
                            selectedImageFile = null,
                            hasValidImage = true,
                            imageValidationError = null
                        )
                    }
                    loadProfileAndData()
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

    fun onStatusChange(status: String) {
        _uiState.update { it.copy(userStatus = status) }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                chatRepository.disconnect()
                val userId = tokenManager.getUserId()
                if (userId != -1) {
                    userRepository.updateActivityStatus(userId, "Nedostupan")
                    userRepository.logoutFromServer(userId)
                }
            } catch (e: Exception) {
                Log.e("LOGOUT_TEST", "Greška: ${e.message}")
            } finally {
                tokenManager.clearData()

                withContext(Dispatchers.Main) {
                    onSuccess()
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        if (::imageValidator.isInitialized) {
            imageValidator.cleanup()
        }
    }

    fun refreshProfile() {
        loadProfileAndData()
    }
}