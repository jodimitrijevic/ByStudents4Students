package com.example.bystudents4students.ui.filter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.FilterRequest
import com.example.bystudents4students.data.repository.FilterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FilterViewModel @Inject constructor(
    private val filterRepository: FilterRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FilterUiState())
    val uiState: StateFlow<FilterUiState> = _uiState

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            try {
                val cities = filterRepository.getCities()
                val interests = filterRepository.getActivityTypes()

                _uiState.update {
                    it.copy(
                        cities = cities,
                        interests = interests
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message ?: "Greška pri učitavanju filtera"
                    )
                }
            }
        }
    }

    fun selectCity(cityId: Int?) {
        _uiState.update {
            it.copy(
                selectedCityId = cityId,
                selectedUniversityId = null,
                selectedFacultyId = null,
                selectedStudyProgramId = null,
                universities = emptyList(),
                faculties = emptyList(),
                studyPrograms = emptyList(),
                subjects = emptyList()
            )
        }

        cityId ?: return

        viewModelScope.launch {
            try {
                val universities = filterRepository.getUniversities(cityId)
                _uiState.update { it.copy(universities = universities) }
            } catch (_: Exception) {}
        }
    }

    fun selectUniversity(universityId: Int?) {
        _uiState.update {
            it.copy(
                selectedUniversityId = universityId,
                selectedFacultyId = null,
                selectedStudyProgramId = null,
                faculties = emptyList(),
                studyPrograms = emptyList(),
                subjects = emptyList()
            )
        }

        universityId ?: return

        viewModelScope.launch {
            try {
                val faculties = filterRepository.getFaculties(universityId)
                _uiState.update { it.copy(faculties = faculties) }
            } catch (_: Exception) {}
        }
    }

    fun selectFaculty(facultyId: Int?) {
        _uiState.update {
            it.copy(
                selectedFacultyId = facultyId,
                selectedStudyProgramId = null,
                studyPrograms = emptyList(),
                subjects = emptyList()
            )
        }

        facultyId ?: return

        viewModelScope.launch {
            try {
                val programs = filterRepository.getStudyPrograms(facultyId)
                _uiState.update { it.copy(studyPrograms = programs) }
            } catch (_: Exception) {}
        }
    }

    fun selectStudyProgram(programId: Int?) {
        _uiState.update {
            it.copy(
                selectedStudyProgramId = programId,
                subjects = emptyList()
            )
        }

        programId ?: return

        viewModelScope.launch {
            try {
                val subjects = filterRepository.getSubjects(programId)
                _uiState.update { it.copy(subjects = subjects) }
            } catch (_: Exception) {}
        }
    }

    fun selectStudyLevel(level: String?) {
        _uiState.update { it.copy(selectedStudyLevel = level) }
    }

    fun selectStudyYear(year: Int?) {
        _uiState.update { it.copy(selectedStudyYear = year) }
    }

    fun selectGender(gender: String?) {
        _uiState.update { it.copy(selectedGender = gender) }
    }

    fun selectActivityType(activityTypeId: Int?) {
        _uiState.update { it.copy(selectedActivityTypeId = activityTypeId) }
    }

    fun selectSubject(subjectId: Int?) {
        _uiState.update { it.copy(selectedSubjectId = subjectId) }
    }

    fun applyFilters(onApply: (FilterRequest) -> Unit) {
        val state = _uiState.value

        onApply(
            FilterRequest(
                cityId = state.selectedCityId,
                universityId = state.selectedUniversityId,
                facultyId = state.selectedFacultyId,
                studyProgramId = state.selectedStudyProgramId,
                studyLevel = state.selectedStudyLevel,
                studyYear = state.selectedStudyYear,
                gender = state.selectedGender,
                activityTypeId = state.selectedActivityTypeId,
                subjectId = state.selectedSubjectId
            )
        )
    }
}
