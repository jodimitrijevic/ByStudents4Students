package com.example.bystudents4students.ui.filter_page

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.FilterRequest
import com.example.bystudents4students.data.repository.CityRepository
import com.example.bystudents4students.data.repository.FacultyRepository
import com.example.bystudents4students.data.repository.InterestRepository
import com.example.bystudents4students.data.repository.StudyProgramRepository
import com.example.bystudents4students.data.repository.UniversityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FilterViewModel @Inject constructor(
    private val universityRepository: UniversityRepository,
    private val cityRepository: CityRepository,
    private val facultyRepository: FacultyRepository,
    private val studyProgramRepository: StudyProgramRepository,
    private val interestRepository: InterestRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FilterUiState())
    val uiState: StateFlow<FilterUiState> = _uiState

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            try {
                val cities = cityRepository.getAllCities()
                val universities = universityRepository.getUniversities()
                val faculties = facultyRepository.getAllFaculties()
                val interests = interestRepository.getAllInterests()

                _uiState.update { it.copy(
                    allCities = cities,
                    allUniversities = universities,
                    allFaculties = faculties,
                    filteredFaculties = faculties,
                    interests = interests
                )}
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Greška pri učitavanju podataka") }
            }
        }
    }

    fun selectStudyLocationType(type: StudyLocationType) {
        _uiState.update { state ->
            state.copy(
                studyLocationType = type,
                selectedCityId = if (type == StudyLocationType.CITY) state.selectedCityId else null,
                selectedUniversityId = if (type == StudyLocationType.UNIVERSITY) state.selectedUniversityId else null,
                filteredFaculties = state.allFaculties,
                selectedFacultyId = null,
                selectedStudyProgramId = null,
                studyPrograms = emptyList()
            )
        }
    }

    fun selectCity(cityId: Int?) {
        _uiState.update { state ->
            val cityName = state.allCities.find { it.id == cityId }?.name
            val newFilteredFaculties = if (cityName != null) {
                state.allFaculties.filter { it.cityName == cityName }
            } else state.allFaculties

            state.copy(
                studyLocationType = StudyLocationType.CITY,
                selectedCityId = cityId,
                selectedUniversityId = null,
                filteredFaculties = newFilteredFaculties,
                selectedFacultyId = null,
                selectedStudyProgramId = null,
                studyPrograms = emptyList()
            )
        }
    }

    fun selectUniversity(universityId: Int?) {
        _uiState.update { state ->
            val uniName = state.allUniversities.find { it.id == universityId }?.name
            val newFilteredFaculties = if (uniName != null) {
                state.allFaculties.filter { it.universityName == uniName }
            } else state.allFaculties

            state.copy(
                studyLocationType = StudyLocationType.UNIVERSITY,
                selectedUniversityId = universityId,
                selectedCityId = null,
                filteredFaculties = newFilteredFaculties,
                selectedFacultyId = null,
                selectedStudyProgramId = null,
                studyPrograms = emptyList()
            )
        }
    }

    fun selectFaculty(facultyId: Int?) {
        _uiState.update { state ->
            if (facultyId == null) {
                state.copy(
                    selectedFacultyId = null,
                    selectedStudyProgramId = null,
                    studyLevelOptions = listOf("BSc", "MSc", "IMAS"),
                    studyPrograms = emptyList(),
                    selectedStudyLevel = null,
                    studyYearOptions = (1..6).toList(),
                    selectedStudyYear = null
                )
            } else {
                val selectedFac = state.allFaculties.find { it.id == facultyId }
                val autoCityId = state.allCities.find { it.name == selectedFac?.cityName }?.id
                val autoUniId = state.allUniversities.find { it.name == selectedFac?.universityName }?.id

                state.copy(
                    selectedFacultyId = facultyId,
                    selectedCityId = autoCityId ?: state.selectedCityId,
                    selectedUniversityId = autoUniId ?: state.selectedUniversityId,
                    selectedStudyProgramId = null,
                    selectedStudyLevel = null,
                    studyPrograms = emptyList(),
                    studyLevelOptions = emptyList(),
                    studyYearOptions = (1..6).toList(),
                    selectedStudyYear = null
                )
            }
        }

        if (facultyId != null) {
            loadStudyLevels(facultyId)

            val currentLevel = _uiState.value.selectedStudyLevel
            if (currentLevel != null) {
                loadStudyPrograms(facultyId, currentLevel)
            } else {
                loadStudyPrograms(facultyId)
            }
        }
    }

    private fun loadStudyLevels(facultyId: Int) {
        viewModelScope.launch {
            try {
                val levels = studyProgramRepository.getStudyLevelsByFaculty(facultyId)
                _uiState.update { it.copy(studyLevelOptions = levels) }
            } catch (e: Exception) { Log.e("FILTER", "Greška nivoi", e) }
        }
    }

    private fun loadStudyPrograms(facultyId: Int, level: String? = null) {
        viewModelScope.launch {
            try {
                val programs = if (level == null) {
                    studyProgramRepository.getStudyProgramsByFaculty(facultyId)
                } else {
                    studyProgramRepository.getStudyProgramsByFacultyAndLevel(facultyId, level)
                }
                _uiState.update { it.copy(studyPrograms = programs) }
            } catch (e: Exception) { Log.e("FILTER", "Greška programi", e) }
        }
    }
    fun loadStudyProgramsByLevel(level: String) {
        viewModelScope.launch {
            try {
                val programs = studyProgramRepository.getStudyProgramsByLevel(level)
                _uiState.update { it.copy(studyPrograms = programs) }
            } catch (e: Exception) {
                Log.e("FILTER", "Greška pri učitavanju programa po nivou: ${e.message}")
                _uiState.update { it.copy(errorMessage = e.message ?: "Greška pri učitavanju") }
            }
        }
    }

    fun selectStudyLevel(level: String?) {
        _uiState.update { state ->
            val yearsForLevel = when (level) {
                "BSc" -> (1..4).toList()
                "MSc" -> (1..3).toList()
                "IMAS" -> (1..6).toList()
                else -> (1..6).toList()
            }

            state.copy(
                selectedStudyLevel = level,
                selectedStudyYear = null,
                selectedStudyProgramId = null,
                studyYearOptions = yearsForLevel
            )
        }

        val currentFacultyId = _uiState.value.selectedFacultyId
        if (currentFacultyId != null && level != null) {
            loadStudyPrograms(currentFacultyId, level)
        } else if (level != null) {
            loadStudyProgramsByLevel(level)
        }
    }

    fun selectStudyProgram(programId: Int?) {
        val selectedProg = _uiState.value.studyPrograms.find { it.id == programId }

        _uiState.update { state ->
            state.copy(
                selectedStudyProgramId = programId,
                selectedStudyLevel = selectedProg?.studyLevel ?: state.selectedStudyLevel
            )
        }

        if (programId != null) {
            loadStudyYears(programId)
        } else {
            _uiState.update { it.copy(studyYearOptions = (1..6).toList()) }
        }
    }

    private fun loadStudyYears(programId: Int) {
        viewModelScope.launch {
            try {
                val duration = studyProgramRepository.getProgramDuration(programId)

                val yearsList = (1..duration).toList()

                _uiState.update { it.copy(studyYearOptions = yearsList) }
            } catch (e: Exception) {
                Log.e("FILTER", "Greška: ${e.message}")

                _uiState.update { it.copy(
                    errorMessage = e.message ?: "Greška pri učitavanju trajanja programa",
                    studyYearOptions = (1..4).toList()
                )}
            }
        }
    }

    fun selectStudyYear(year: Int?) = _uiState.update { it.copy(selectedStudyYear = year) }

    fun selectGender(gender: String?) = _uiState.update { it.copy(selectedGender = gender) }

    fun toggleInterest(interestId: Int) {
        _uiState.update { state ->
            val currentIds = state.selectedInterestIds
            val newIds = if (currentIds.contains(interestId)) {
                currentIds - interestId
            } else {
                currentIds + interestId
            }
            state.copy(selectedInterestIds = newIds)
        }
    }

    fun selectStatus(status: String?) {
        _uiState.update { state ->
            state.copy(selectedStatus = status)
        }
    }

    fun buildFilterRequest(): FilterRequest {
        val s = _uiState.value
        return FilterRequest(
            cityId = s.selectedCityId,
            universityId = s.selectedUniversityId,
            facultyId = s.selectedFacultyId,
            studyProgramId = s.selectedStudyProgramId,
            studyLevel = s.selectedStudyLevel,
            studyYear = s.selectedStudyYear,
            gender = s.selectedGender,
            activityTypeInterestIds = s.selectedInterestIds.toList(),
            status = s.selectedStatus
        )
    }

    fun resetFilters() {
        _uiState.update { state ->
            state.copy(
                studyLocationType = StudyLocationType.CITY,
                selectedCityId = null,
                selectedUniversityId = null,
                selectedFacultyId = null,
                selectedStudyProgramId = null,
                selectedStudyLevel = null,
                selectedStudyYear = null,
                selectedGender = null,
                selectedStatus = null,
                selectedInterestIds = emptySet(),

                filteredFaculties = state.allFaculties,
                studyPrograms = emptyList(),
                studyLevelOptions = listOf("BSc", "MSc", "IMAS"),
                studyYearOptions = (1..6).toList(),
                errorMessage = null
            )
        }
    }
}