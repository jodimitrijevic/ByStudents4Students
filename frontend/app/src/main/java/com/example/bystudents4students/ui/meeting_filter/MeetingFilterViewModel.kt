package com.example.bystudents4students.ui.meeting_filter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.Faculty
import com.example.bystudents4students.data.model.Interest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import com.example.bystudents4students.data.model.RecommendedMeetingFilter
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.Subject
import com.example.bystudents4students.data.model.University
import com.example.bystudents4students.data.repository.FacultyRepository
import com.example.bystudents4students.data.repository.InterestRepository
import com.example.bystudents4students.data.repository.StudyProgramRepository
import com.example.bystudents4students.data.repository.SubjectRepository
import com.example.bystudents4students.data.repository.UniversityRepository
import kotlinx.coroutines.launch

@HiltViewModel
class MeetingFilterViewModel @Inject constructor(
    private val universityRepository: UniversityRepository,
    private val interestRepository: InterestRepository,
    private val facultyRepository: FacultyRepository,
    private val studyProgramRepository: StudyProgramRepository,
    private val subjectRepository: SubjectRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MeetingFilterUiState())
    val uiState: StateFlow<MeetingFilterUiState> = _uiState

    init {
        loadActivityTypes()
    }

    private fun loadActivityTypes() {
        viewModelScope.launch {
            try {
                val interests = interestRepository.getInterests()
                val types = interests.filter { it.interestCategoryName == "Tipovi Aktivnosti" }
                _uiState.update { it.copy(activityTypes = types) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Greška pri učitavanju tipova") }
            }
        }
    }

    fun selectActivityType(type: Interest?) {
        _uiState.update { it.copy(
            activityTypeId = type?.id,
            activityTypeName = type?.name,
            selectedUniversity = null, selectedFaculty = null, selectedStudyLevel = null,
            selectedStudyProgram = null, selectedStudyYear = null, selectedSubject = null,
            subjectId = null,
            universities = emptyList(), faculties = emptyList(), studyPrograms = emptyList(),
            studyYears = emptyList(), subjects = emptyList()
        ) }
        if (type?.name in listOf("Učenje", "Projekat")) loadUniversities()
    }

    private fun loadUniversities() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingUniversities = true) }
            try {
                val unis = universityRepository.getUniversities()
                _uiState.update { it.copy(universities = unis, isLoadingUniversities = false) }
            } catch (e: Exception) { _uiState.update { it.copy(isLoadingUniversities = false) } }
        }
    }

    fun selectUniversity(uni: University?) {
        _uiState.update { it.copy(
            selectedUniversity = uni, selectedFaculty = null, selectedStudyLevel = null,
            selectedStudyProgram = null, selectedStudyYear = null, selectedSubject = null,
            faculties = emptyList(), studyPrograms = emptyList(), studyYears = emptyList(), subjects = emptyList()
        ) }
        uni?.id?.let { loadFaculties(it) }
    }

    private fun loadFaculties(uniId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingFaculties = true) }
            try {
                val facs = facultyRepository.getFacultiesByUniversity(uniId)
                _uiState.update { it.copy(faculties = facs, isLoadingFaculties = false) }
            } catch (e: Exception) { _uiState.update { it.copy(isLoadingFaculties = false) } }
        }
    }

    fun selectFaculty(fac: Faculty?) {
        _uiState.update { it.copy(
            selectedFaculty = fac, selectedStudyLevel = null,
            selectedStudyProgram = null, selectedStudyYear = null, selectedSubject = null,
            studyPrograms = emptyList(), studyYears = emptyList(), subjects = emptyList()
        ) }
        fac?.id?.let { loadStudyLevels(it) }
    }

    private fun loadStudyLevels(facId: Int) {
        viewModelScope.launch {
            try {
                val levels = studyProgramRepository.getStudyLevelsByFaculty(facId)
                _uiState.update { it.copy(studyLevels = levels) }
            } catch (e: Exception) {}
        }
    }

    fun selectStudyLevel(level: String) {
        _uiState.update { it.copy(
            selectedStudyLevel = level, selectedStudyProgram = null,
            selectedStudyYear = null, selectedSubject = null,
            studyPrograms = emptyList(), studyYears = emptyList(), subjects = emptyList()
        ) }
        val facId = _uiState.value.selectedFaculty?.id ?: return
        loadStudyPrograms(facId, level)
    }

    private fun loadStudyPrograms(facId: Int, level: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPrograms = true) }
            try {
                val progs = studyProgramRepository.getStudyProgramsByFacultyAndLevel(facId, level)
                _uiState.update { it.copy(studyPrograms = progs, isLoadingPrograms = false) }
            } catch (e: Exception) { _uiState.update { it.copy(isLoadingPrograms = false) } }
        }
    }

    fun selectStudyProgram(prog: StudyProgram?) {
        _uiState.update { it.copy(
            selectedStudyProgram = prog, selectedStudyYear = null,
            selectedSubject = null, studyYears = emptyList(), subjects = emptyList()
        ) }
        prog?.id?.let { loadStudyYears(id = it) }
    }

    private fun loadStudyYears(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingYears = true) }
            try {
                val years = subjectRepository.getStudyYearsByProgram(id)
                _uiState.update { it.copy(studyYears = years, isLoadingYears = false) }
            } catch (e: Exception) { _uiState.update { it.copy(isLoadingYears = false) } }
        }
    }

    fun selectStudyYear(year: Int) {
        _uiState.update { it.copy(selectedStudyYear = year, selectedSubject = null, subjects = emptyList()) }
        val progId = _uiState.value.selectedStudyProgram?.id ?: return
        loadSubjects(progId, year)
    }

    private fun loadSubjects(progId: Int, year: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSubjects = true) }
            try {
                val subs = subjectRepository.getSubjectsByProgramAndYear(progId, year)
                _uiState.update { it.copy(subjects = subs, isLoadingSubjects = false) }
            } catch (e: Exception) { _uiState.update { it.copy(isLoadingSubjects = false) } }
        }
    }

    fun selectSubject(sub: Subject?) {
        _uiState.update { it.copy(selectedSubject = sub, subjectId = sub?.id) }
    }

    fun setTitle(v: String) = _uiState.update { it.copy(title = v) }
    fun setIsOnline(v: Boolean?) = _uiState.update { it.copy(isOnline = v, locationQuery = if(v == true) "" else it.locationQuery) }
    fun setLocationQuery(v: String) = _uiState.update { it.copy(locationQuery = v) }
    fun setGender(v: String?) = _uiState.update { it.copy(gender = v) }
    fun setGroupType(v: String?) = _uiState.update { it.copy(groupType = v) }
    fun setDate(v: String?) = _uiState.update { it.copy(date = v) }
    fun setTimeFrom(v: String?) = _uiState.update { it.copy(timeFrom = v) }
    fun setTimeTo(v: String?) = _uiState.update { it.copy(timeTo = v) }

    fun resetFilters() {
        val currentTypes = _uiState.value.activityTypes
        _uiState.value = MeetingFilterUiState(activityTypes = currentTypes,)
    }

    fun buildFilter() = RecommendedMeetingFilter(
        title = _uiState.value.title.ifBlank { null },
        activityTypeId = _uiState.value.activityTypeId,
        subjectId = _uiState.value.subjectId,
        gender = if (_uiState.value.gender == "Nije bitno") null else _uiState.value.gender,
        isOnline = _uiState.value.isOnline,
        location = if (_uiState.value.isOnline == false) _uiState.value.locationQuery.ifBlank { null } else null,
        groupType = _uiState.value.groupType,
        date = _uiState.value.date,
        timeFrom = _uiState.value.timeFrom,
        timeTo = _uiState.value.timeTo
    )
}
