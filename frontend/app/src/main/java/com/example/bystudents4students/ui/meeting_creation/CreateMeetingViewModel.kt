package com.example.bystudents4students.ui.meeting_creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.Faculty
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MeetingCreateRequest
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.Subject
import com.example.bystudents4students.data.model.University
import com.example.bystudents4students.data.repository.MeetingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateMeetingViewModel @Inject constructor(
    private val meetingRepository: MeetingRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CreateMeetingUiState())
    val uiState: StateFlow<CreateMeetingUiState> = _uiState

    init {
        loadActivityTypes()
    }

    private fun loadActivityTypes() {
        viewModelScope.launch {
            try {
                val allInterests = meetingRepository.getInterests()

                val activityTypes = allInterests.filter {
                    it.interestCategoryName == "Tipovi Aktivnosti"
                }

                _uiState.update {
                    it.copy(activityTypes = activityTypes)
                }
            } catch (e: Exception) {

            }
        }
    }

    fun setTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }

    fun setActivityTypes(types: List<Interest>) {
        _uiState.value = _uiState.value.copy(activityTypes = types)
    }

    fun selectActivityType(activityType: Interest?) {
        _uiState.update {
            it.copy(
                selectedActivityType = activityType,
                selectedUniversity = null,
                selectedFaculty = null,
                selectedStudyProgram = null,
                selectedSubject = null,
                universities = emptyList(),
                faculties = emptyList(),
                studyPrograms = emptyList(),
                subjects = emptyList()
            )
        }

        if (activityType?.name in listOf("Učenje", "Projekat")) {
            loadUniversities()
        }
    }

    private fun loadUniversities() {
        viewModelScope.launch {
            val universities = meetingRepository.getUniversities()
            _uiState.update { it.copy(universities = universities) }
        }
    }

    fun selectUniversity(university: University?) {
        _uiState.update {
            it.copy(
                selectedUniversity = university,
                selectedFaculty = null,
                selectedStudyProgram = null,
                selectedSubject = null,
                faculties = emptyList(),
                studyPrograms = emptyList(),
                subjects = emptyList()
            )
        }

        loadFaculties(university?.id)
    }

    private fun loadFaculties(universityId: Int?) {
        viewModelScope.launch {
            val faculties = if (universityId == null) {
                meetingRepository.getAllFaculties()
            } else {
                meetingRepository.getFacultiesByUniversity(universityId)
            }

            _uiState.update { it.copy(faculties = faculties) }
        }
    }

    fun selectFaculty(faculty: Faculty?) {
        _uiState.update {
            it.copy(
                selectedFaculty = faculty,
                selectedStudyLevel = null,
                selectedStudyProgram = null,
                selectedSubject = null,
                studyLevels = emptyList(),
                studyPrograms = emptyList(),
                subjects = emptyList()
            )
        }

        faculty?.id?.let { loadStudyLevels(it) }
    }

    private fun loadStudyLevels(facultyId: Int) {
        viewModelScope.launch {
            val levels = meetingRepository.getStudyLevelsByFaculty(facultyId)
            _uiState.update { it.copy(studyLevels = levels) }
        }
    }

    fun selectStudyLevel(level: String) {
        val facultyId = _uiState.value.selectedFaculty?.id ?: return

        _uiState.update {
            it.copy(
                selectedStudyLevel = level,
                selectedStudyProgram = null,
                selectedSubject = null,
                studyPrograms = emptyList(),
                subjects = emptyList()
            )
        }

        loadStudyProgramsByLevel(facultyId, level)
    }

    private fun loadStudyProgramsByLevel(facultyId: Int, level: String) {
        viewModelScope.launch {
            val programs =
                meetingRepository.getStudyProgramsByFacultyAndLevel(facultyId, level)

            _uiState.update { it.copy(studyPrograms = programs) }
        }
    }

    fun selectStudyProgram(program: StudyProgram?) {
        _uiState.update {
            it.copy(
                selectedStudyProgram = program,
                selectedStudyYear = null,  // resetuj godinu
                selectedSubject = null,
                studyYears = emptyList(),  // resetuj godine
                subjects = emptyList()
            )
        }

        program?.id?.let { loadStudyYears(it) }
    }

    private fun loadStudyYears(programId: Int) {
        viewModelScope.launch {
            try {
                val years = meetingRepository.getStudyYearsByProgram(programId)
                _uiState.update { it.copy(studyYears = years) }
            } catch (e: Exception) {
                // obradi grešku ako treba
                _uiState.update { it.copy(studyYears = emptyList()) }
            }
        }
    }

    fun selectStudyYear(year: Int) {
        val programId = _uiState.value.selectedStudyProgram?.id ?: return

        _uiState.update {
            it.copy(
                selectedStudyYear = year,
                selectedSubject = null,
                subjects = emptyList()
            )
        }

        loadSubjectsByProgramAndYear(programId, year)
    }

    private fun loadSubjectsByProgramAndYear(programId: Int, year: Int) {
        viewModelScope.launch {
            try {
                val subjects = meetingRepository.getSubjectsByProgramAndYear(programId, year)
                _uiState.update { it.copy(subjects = subjects) }
            } catch (e: Exception) {
                _uiState.update { it.copy(subjects = emptyList()) }
            }
        }
    }

    fun setSubjects(subjects: List<Subject>) {
        _uiState.value = _uiState.value.copy(subjects = subjects)
    }

    fun selectSubject(subject: Subject?) {
        _uiState.value = _uiState.value.copy(selectedSubject = subject)
    }

    fun setMeetingMode(mode: String?) {
        _uiState.value = _uiState.value.copy(meetingMode = mode)
    }

    fun setLocation(location: String) {
        _uiState.value = _uiState.value.copy(location = location)
    }

    fun setTimeFrom(time: String) {
        _uiState.value = _uiState.value.copy(timeFrom = time)
    }

    fun setTimeTo(time: String) {
        _uiState.value = _uiState.value.copy(timeTo = time)
    }

    fun setDate(newDate: String) {
        _uiState.value = _uiState.value.copy(date = newDate)
    }

    fun setParticipantCount(count: Int) {
        _uiState.value = _uiState.value.copy(participantCount = count)
    }

    fun selectGender(gender: String) {
        _uiState.value = _uiState.value.copy(selectedGender = gender)
    }

    fun selectGroupType(type: String) {
        _uiState.update { state ->
            val count = when (type) {
                "1-na-1" -> 2
                "Mala grupa" -> state.participantCount.coerceIn(2, 5)
                "Velika grupa" -> state.participantCount.coerceAtLeast(6)
                else -> state.participantCount
            }

            state.copy(
                selectedGroupType = type,
                participantCount = count
            )
        }
    }

    fun setType(type: String) {
        _uiState.update { it.copy(selectedType = type) }
    }

    fun setUserId(id: Int) {
        _uiState.update { it.copy(userId = id) }
    }

    private fun formatTimeForBackend(time: String): String {
        return if (time.matches(Regex("\\d{2}:\\d{2}"))) {
            "$time:00"
        } else {
            time
        }
    }

    fun createMeeting(
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val ui = _uiState.value

        if (ui.title.isBlank()) {
            onError("Naziv sastanka je obavezan")
            return
        }
        if (ui.selectedActivityType == null) {
            onError("Izaberi tip aktivnosti")
            return
        }
        if (ui.meetingMode == "Uživo" && ui.location.isBlank()) {
            onError("Lokacija je obavezna za uživo sastanke")
            return
        }
        if (ui.selectedActivityType?.name in listOf("Učenje", "Projekat")) {
            if (ui.selectedSubject == null) {
                onError("Izaberite predmet")
                return
            }
        }
        if (ui.selectedStudyLevel == null) {
            onError("Izaberite nivo studija")
            return
        }
        if (ui.timeFrom.isBlank() || ui.timeTo.isBlank()) {
            onError("Izaberite vreme sastanka")
            return
        }
        if (ui.date.isBlank()) {
            onError("Izaberite datum")
            return
        }

        val dto = MeetingCreateRequest(
            title = ui.title,
            activityTypeId = ui.selectedActivityType.id,
            subjectId = ui.selectedSubject?.id,
            gender = ui.selectedGender,
            timeFrom = formatTimeForBackend(ui.timeFrom),
            timeTo = formatTimeForBackend(ui.timeTo),
            date = ui.date,
            location = ui.location,
            groupType = ui.selectedGroupType ?: "1-na-1",
            participantCount = ui.participantCount,
            type = ui.selectedType,
            userId = ui.userId
        )

        viewModelScope.launch {
            try {
                val response = meetingRepository.createMeeting(dto)

                if (response.isSuccessful) {
                    onSuccess()
                } else {
                    val errorBody = response.errorBody()?.string()
                    onError("Greška ${response.code()}: $errorBody")
                }
            } catch (e: Exception) {
                onError("Greška: ${e.localizedMessage ?: "Nepoznata greška"}")
            }
        }
    }
}