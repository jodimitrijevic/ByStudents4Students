package com.example.bystudents4students.ui.profile_creation

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.CompleteImageValidator
import com.example.bystudents4students.data.model.InterestCategory
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.UserCreateRequest
import com.example.bystudents4students.data.repository.InterestRepository
import com.example.bystudents4students.data.repository.StudyProgramRepository
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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

    private val _profileSaved = MutableStateFlow(false)
    val profileSaved: StateFlow<Boolean> = _profileSaved.asStateFlow()

    private val allGenders = listOf("Muški", "Ženski", "Drugo")

    private lateinit var imageValidator: CompleteImageValidator

    val filteredPrograms: List<StudyProgram>
        get() = uiState.value.studyPrograms.filter { it.studyLevel == uiState.value.studyLevel }

    val filteredYearsOfStudy: List<Int>
        get() {
            val selectedProgram = uiState.value.studyPrograms.find { it.id == uiState.value.selectedStudyProgramId }
            return selectedProgram?.let { (1..it.duration).toList() } ?: emptyList()
        }

    fun initializeImageValidator(context: Context) {
        imageValidator = CompleteImageValidator(context)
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
                _uiState.update { it.copy(generalErrorMessage = "Greška pri učitavanju programa: ${e.localizedMessage}") }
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
                _uiState.update { it.copy(generalErrorMessage = "Greška pri učitavanju interesovanja: ${e.localizedMessage}") }
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun setFirstName(name: String) {
        val error = getNameErrorMessage(name)
        _uiState.update {
            it.copy(
                firstName = name,
                firstNameError = error
            )
        }
        validateFormAndSetErrors()
    }

    fun setLastName(name: String) {
        val error = getNameErrorMessage(name)
        _uiState.update {
            it.copy(
                lastName = name,
                lastNameError = error
            )
        }
        validateFormAndSetErrors()
    }

    fun setStudyLevel(level: String) {
        _uiState.update {
            it.copy(
                studyLevel = level,
                selectedStudyProgramId = 0,
                yearOfStudy = 0
            )
        }
        validateFormAndSetErrors()
    }

    fun setYearOfStudy(year: Int) {
        _uiState.update {
            it.copy(yearOfStudy = year)
        }
        validateFormAndSetErrors()
    }

    fun setGender(gender: String) {
        _uiState.update {
            it.copy(gender = gender)
        }
        validateFormAndSetErrors()
    }

    fun setStudyProgram(programId: Int) {
        _uiState.update {
            it.copy(
                selectedStudyProgramId = programId,
                yearOfStudy = 0
            )
        }
        validateFormAndSetErrors()
    }

    fun toggleInterest(id: Int) {
        _uiState.update {
            val updated = if (it.selectedInterestIds.contains(id))
                it.selectedInterestIds - id
            else
                it.selectedInterestIds + id

            it.copy(selectedInterestIds = updated)
        }
        validateFormAndSetErrors()
    }

    fun setProfileImage(uri: Uri?) {
        _uiState.update {
            it.copy(profileImageUri = uri)
        }
        validateFormAndSetErrors()
    }

    fun setProfileImageWithValidation(uri: Uri?, context: Context) {
        if (uri == null) {
            setProfileImage(null)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isValidatingImage = true) }

            val result = imageValidator.validateProfileImage(uri)

            if (result.isValid) {
                _uiState.update {
                    it.copy(
                        profileImageUri = uri,
                        isValidatingImage = false,
                        imageValidationError = null
                    )
                }
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Slika je uspešno postavljena", Toast.LENGTH_SHORT).show()
                }
            } else {
                _uiState.update {
                    it.copy(
                        isValidatingImage = false,
                        imageValidationError = result.errorMessage
                    )
                }
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, result.errorMessage ?: "Nevalidna slika", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun setStatus(newStatus: String) {
        _uiState.update {
            it.copy(userStatus = newStatus)
        }
        validateFormAndSetErrors()
    }

    private fun validateFormAndSetErrors() {
        val state = _uiState.value

        val profileImageError = if (state.profileImageUri == null && state.hasSubmittedAttempt) {
            "Profilna slika je obavezna"
        } else null

        val firstNameError = getNameErrorMessage(state.firstName)
        val lastNameError = getNameErrorMessage(state.lastName)
        val isStudyProgramSelected = state.selectedStudyProgramId != 0
        val isStudyLevelSet = state.studyLevel.isNotBlank()
        val isYearOfStudyValid = state.yearOfStudy > 0
        val isStatusSelected = state.userStatus != "Odaberite status aktivnosti"
        val isAtLeastOneInterestSelected = state.selectedInterestIds.isNotEmpty()

        val isValid = firstNameError == null &&
                lastNameError == null &&
                isStudyProgramSelected &&
                isStudyLevelSet &&
                isYearOfStudyValid &&
                profileImageError == null &&
                isStatusSelected &&
                isAtLeastOneInterestSelected

        _uiState.update {
            it.copy(
                firstNameError = firstNameError,
                lastNameError = lastNameError,
                profileImageError = profileImageError,
                isFormValid = isValid,
                generalErrorMessage = null
            )
        }
    }

    fun getNameErrorMessage(name: String): String? {
        if (name.isEmpty()) return "Polje je obavezno"
        if (name.length < 2) return "Mora imati najmanje 2 karaktera"
        if (!name[0].isUpperCase()) return "Prvo slovo mora biti veliko"
        if (name.drop(1).any { !it.isLowerCase() }) return "Ostala slova moraju biti mala"
        return null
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
            interestIds = state.selectedInterestIds.toList(),
            status = state.userStatus
        )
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
        Log.d("ProfileViewModel", "submitProfile called")
        viewModelScope.launch {
            _uiState.update { it.copy(hasSubmittedAttempt = true) }
            val currentState = uiState.value

            if (currentState.profileImageUri == null) {
                _uiState.update {
                    it.copy(
                        generalErrorMessage = "Profilna slika je obavezna",
                        isLoading = false,
                        successMessage = null
                    )
                }
                return@launch
            }

            if (!currentState.isFormValid) {
                _uiState.update {
                    it.copy(
                        generalErrorMessage = "Forma nije validna, proverite podatke.",
                        successMessage = null
                    )
                }
                return@launch
            }

            _uiState.update {
                it.copy(
                    isLoading = true,
                    generalErrorMessage = null,
                    successMessage = null
                )
            }

            try {
                val imageFile = currentState.profileImageUri?.let { uriToFile(it, context) }
                val request = gatherProfileData()
                Log.d("ProfileViewModel", "Sending status: ${request.status}")

                val result = userRepository.updateUserProfileWithToken(userId, request, imageFile)
                result.onSuccess { userWithToken ->
                    _uiState.update {
                        it.copy(
                            isSubmitted = true,
                            isLoading = false,
                            successMessage = "Profil uspešno kreiran!",
                            generalErrorMessage = null
                        )
                    }
                    _profileSaved.value = true
                }.onFailure { exception ->
//                    val errorBody = exception.errorBody()?.string()
//                    Log.e("ProfileViewModel", "Server error ${response.code()}: $errorBody")
//
//                    val userMessage = when (response.code()) {
//                        400 -> "Podaci nisu validni. Proverite obavezna polja i format unosa."
//                        401 -> "Niste ovlašćeni. Molimo prijavite se ponovo."
//                        500 -> "Došlo je do greške na serveru. Pokušajte kasnije."
//                        else -> "Greška prilikom čuvanja podataka. Pokušajte ponovo."
//                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalErrorMessage = exception.message ?: "Greška prilikom čuvanja podataka.",
                            successMessage = null
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Exception during profile submit", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        generalErrorMessage = "Nešto nije u redu. Molimo pokušajte ponovo kasnije.",
                        successMessage = null
                    )
                }
            }
        }
    }

    fun setGeneralErrorMessage(message: String?) {
        _uiState.update { it.copy(generalErrorMessage = message) }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(generalErrorMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        if (::imageValidator.isInitialized) {
            imageValidator.cleanup()
        }
    }
}