package com.example.bystudents4students.ui.filter

import android.util.Log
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
                val universities = filterRepository.getUniversities()
                val interests = filterRepository.getActivityTypes(2)

                _uiState.update {
                    it.copy(
                        cities = cities,
                        universities = universities,
                        interests = interests
                    )
                }
            } catch (e: Exception) {
                Log.e("FILTER", "Error loading initial data", e)
                _uiState.update {
                    it.copy(
                        errorMessage = e.message ?: "Greška pri učitavanju filtera"
                    )
                }
            }
        }
    }

    fun selectCity(cityId: Int?) {
        Log.d("FILTER", "City selected: $cityId")

        _uiState.update {
            it.copy(
                selectedCityId = cityId
            )
        }
    }

    fun selectUniversity(universityId: Int?) {
        Log.d("FILTER", "University selected: $universityId")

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
                _uiState.update {
                    it.copy(faculties = faculties)
                }
            } catch (e: Exception) {
                Log.e("FILTER", "Error loading faculties", e)
            }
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
                _uiState.update {
                    it.copy(studyPrograms = programs)
                }
            } catch (e: Exception) {
                Log.e("FILTER", "Error loading study programs", e)
            }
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
                _uiState.update {
                    it.copy(subjects = subjects)
                }
            } catch (e: Exception) {
                Log.e("FILTER", "Error loading subjects", e)
            }
        }
    }


    fun selectStudyLevel(level: String?) {
        _uiState.update { it.copy(selectedStudyLevel = level) }
    }

    fun selectStudyYear(year: Int?) {
        _uiState.update { it.copy(selectedStudyYear = year) }
    }

    fun selectGender(gender: String?) {
        val mapped = when (gender) {
            "Muški" -> "Male"
            "Ženski" -> "Female"
            else -> null
        }

        _uiState.update {
            it.copy(selectedGender = mapped)
        }
    }

    fun selectActivityType(activityTypeId: Int?) {
        _uiState.update { it.copy(selectedActivityTypeId = activityTypeId) }
    }

    fun selectSubject(subjectId: Int?) {
        _uiState.update { it.copy(selectedSubjectId = subjectId) }
    }

    fun buildFilterRequest(): FilterRequest {
        val state = _uiState.value

        return FilterRequest(
            cityId = state.selectedCityId,
            universityId = state.selectedUniversityId,
            facultyId = state.selectedFacultyId,
            studyProgramId = state.selectedStudyProgramId,
            studyLevel = state.selectedStudyLevel,
            studyYear = state.selectedStudyYear,
            gender = state.selectedGender,
            activityTypeInterestIds =
                state.selectedActivityTypeId?.let { listOf(it) },
            subjectId = state.selectedSubjectId
        )
    }
}
