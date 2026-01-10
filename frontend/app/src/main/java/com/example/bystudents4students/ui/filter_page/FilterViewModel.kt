package com.example.bystudents4students.ui.filter

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.FilterRequest
import com.example.bystudents4students.data.repository.CityRepository
import com.example.bystudents4students.data.repository.FacultyRepository
import com.example.bystudents4students.data.repository.FilterRepository
import com.example.bystudents4students.data.repository.InterestRepository
import com.example.bystudents4students.data.repository.StudyProgramRepository
import com.example.bystudents4students.data.repository.SubjectRepository
import com.example.bystudents4students.data.repository.UniversityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.scopes.ViewModelScoped
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FilterViewModel @Inject constructor(
    private val filterRepository: FilterRepository,
    private val universityRepository : UniversityRepository,
    private val cityRepository: CityRepository,
    private val facultyRepository: FacultyRepository,
    private val subjectRepository: SubjectRepository,
    private val studyProgramRepository: StudyProgramRepository,
    //private val interestRepository: InterestRepository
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
                val interests = filterRepository.getActivityTypes(2) //prepraviti

                _uiState.update {
                    it.copy(
                        cities = cities,
                        universities = universities,
                        faculties = faculties,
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

        viewModelScope.launch {
            val cityName = cityId?.let {
                try {
                    cityRepository.getCityById(it).name
                } catch (e: Exception) {
                    Log.e("Filter", "Greška prilikom uzimanja grada po id-u", e)
                    null
                }
            }

            _uiState.update { state ->
                val allFaculties = facultyRepository.getAllFaculties()
                val filteredFaculties = cityName?.let { name ->
                    allFaculties.filter { it.cityName == name }
                } ?: allFaculties

                val filteredUniversities = state.universities.filter { uni ->
                    filteredFaculties.any { it.universityName == uni.name }
                }

                val newSelectedFacultyId = state.selectedFacultyId?.takeIf { id ->
                    filteredFaculties.any { it.id == id }
                }
                val newSelectedUniversityId = state.selectedUniversityId?.takeIf { id ->
                    filteredUniversities.any { it.id == id }
                }

                state.copy(
                    selectedCityId = cityId,
                    faculties = filteredFaculties,
                    universities = filteredUniversities,
                    selectedFacultyId = newSelectedFacultyId,
                    selectedUniversityId = newSelectedUniversityId,
                    selectedStudyProgramId = null,
                    selectedSubjectId = null,
                    studyPrograms = emptyList(),
                    subjects = emptyList()
                )
            }
        }
    }

    fun selectUniversity(universityId: Int?) {
        Log.d("FILTER", "University selected: $universityId")

        viewModelScope.launch {
            val validFaculties = universityId?.let {
                try {
                    facultyRepository.getFacultiesByUniversity(it)
                } catch (e: Exception) {
                    Log.e("Filter", "Greška prilikom učitavanja fakulteta", e)
                    emptyList()
                }
            } ?: emptyList()

            _uiState.update { state ->
                val validCities = state.cities.filter { city ->
                    validFaculties.any { it.cityName == city.name }
                }

                val newSelectedFacultyId = if (state.selectedFacultyId != null &&
                    validFaculties.any { it.id == state.selectedFacultyId }
                ) state.selectedFacultyId else null

                val newSelectedCityId = if (state.selectedCityId != null &&
                    validCities.any { it.id == state.selectedCityId }
                ) state.selectedCityId else null

                val newSelectedStudyProgramId = if (newSelectedFacultyId != null) state.selectedStudyProgramId else null
                val newSubjects = if (newSelectedFacultyId != null) state.subjects else emptyList()

                state.copy(
                    selectedUniversityId = universityId,
                    faculties = validFaculties,
                    cities = validCities,
                    selectedFacultyId = newSelectedFacultyId,
                    selectedCityId = newSelectedCityId,
                    selectedStudyProgramId = newSelectedStudyProgramId,
                    selectedSubjectId = null,
                    studyPrograms = if (newSelectedFacultyId != null) state.studyPrograms else emptyList(),
                    subjects = newSubjects
                )
            }
        }
    }



    fun selectFaculty(facultyId: Int?) {
        Log.d("FILTER", "Faculty selected: $facultyId")

        viewModelScope.launch {
            _uiState.update { state ->
                val selectedFaculty = state.faculties.firstOrNull { it.id == facultyId }

                val newSelectedCityId = selectedFaculty?.let { faculty ->
                    state.cities.firstOrNull { it.name == faculty.cityName }?.id
                }

                val newSelectedUniversityId = selectedFaculty?.let { faculty ->
                    state.universities.firstOrNull { it.name == faculty.universityName }?.id
                }

                state.copy(
                    selectedFacultyId = facultyId,
                    selectedCityId = newSelectedCityId,
                    selectedUniversityId = newSelectedUniversityId,
                    selectedStudyProgramId = null,
                    selectedSubjectId = null,
                    studyPrograms = emptyList(),
                    subjects = emptyList()
                )
            }

            facultyId ?: return@launch

            try {
                val programs = studyProgramRepository.getStudyProgramsByFaculty(facultyId)
                Log.d("Medicinski", "Study programs for faculty $facultyId: $programs")
                _uiState.update {
                    it.copy(studyPrograms = programs)
                }
            } catch (e: Exception) {
                Log.e("FILTER", "Greška prilikom učitavanja studijskih programa", e)
            }
        }
    }



    fun selectStudyProgram(programId: Int?) {
        Log.d("Filter", "StudyProgram selected: $programId")

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    selectedStudyProgramId = programId,
                    selectedSubjectId = null,
                    subjects = emptyList()
                )
            }

            if (programId == null) return@launch

            try {
                val subjects = subjectRepository.getSubjectsByProgram(programId)
                Log.d("Filter", "Fetched subjects: $subjects")
                _uiState.update { state ->
                    state.copy(
                        subjects = subjects
                    )
                }
            } catch (e: Exception) {
                Log.e("Filter", "Greska prilikom ucitavanja predmeta", e)
                _uiState.update { state ->
                    state.copy(subjects = emptyList())
                }
            }
        }
    }






    fun selectStudyLevel(level: String?) {
        Log.d("Filter", "Izabrana je godina studija: $level")
        _uiState.update { state ->
            state.copy(selectedStudyLevel = level)
        }
    }

    fun selectStudyYear(year: Int?) {
        Log.d("Filter", "Izabrana je godina studija: $year")
        _uiState.update { state ->
            val level = state.selectedStudyLevel
            if (level == null) {
                Log.d("Filter", "Ne mozemo izabrati godinu studija ako nismo izabrali nivo studija")
                state.copy(selectedStudyYear = null)
            } else {
                state.copy(selectedStudyYear = year)
            }
        }
    }



    fun selectGender(gender: String?) {
        val mapped = when (gender) {
            "Muški" -> "Muško"
            "Ženski" -> "Žensko"
            "Nije bitno" -> "Nije bitno"
            else -> null
        }

        Log.d("Filter", "Gender selected: $mapped")
        _uiState.update { state ->
            state.copy(selectedGender = mapped)
        }
    }

    fun selectActivityType(activityTypeId: Int?) {
        Log.d("Filter", "Activity type selected: $activityTypeId")
        _uiState.update { state ->
            state.copy(selectedActivityTypeId = activityTypeId)
        }
    }

    fun selectSubject(subjectId: Int?) {
    _uiState.update { state ->
        val selected = if (state.selectedStudyProgramId == null) {
            null
        } else {
            state.subjects.firstOrNull { it.id == subjectId }?.id
        }

        Log.d("Filter", "Subject selected: $selected")
        state.copy(selectedSubjectId = selected)
    }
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
