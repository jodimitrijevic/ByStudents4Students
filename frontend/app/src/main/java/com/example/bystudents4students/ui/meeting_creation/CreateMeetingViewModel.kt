package com.example.bystudents4students.ui.meeting_creation

import android.os.Build
import android.webkit.URLUtil
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.data.model.*
import com.example.bystudents4students.data.repository.FacultyRepository
import com.example.bystudents4students.data.repository.InterestRepository
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.data.repository.StudyProgramRepository
import com.example.bystudents4students.data.repository.SubjectRepository
import com.example.bystudents4students.data.repository.UniversityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateMeetingViewModel @Inject constructor(
    private val universityRepository: UniversityRepository,
    private val interestRepository: InterestRepository,
    private val facultyRepository: FacultyRepository,
    private val studyProgramRepository: StudyProgramRepository,
    private val subjectRepository: SubjectRepository,
    private val meetingRepository: MeetingRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateMeetingUiState())
    val uiState: StateFlow<CreateMeetingUiState> = _uiState

    private val _isLocationValid = MutableStateFlow(true)
    val isLocationValid: StateFlow<Boolean> = _isLocationValid

    init {
        initializeUserId()
        loadActivityTypes()
    }

    private fun initializeUserId() {
        val savedUserId = tokenManager.getUserId()
        if (savedUserId != -1) {
            _uiState.update { it.copy(userId = savedUserId) }
        }
    }
    private fun setError(message: String) {
        _uiState.update { it.copy(globalError = message) }
    }

    private fun clearError() {
        _uiState.update { it.copy(globalError = null) }
    }

    private fun loadActivityTypes() {
        viewModelScope.launch {
            try {
                val interests = interestRepository.getInterests()
                val activityTypes =
                    interests.filter { it.interestCategoryName == "Tipovi Aktivnosti" }

                _uiState.update { it.copy(activityTypes = activityTypes) }
            } catch (e: Exception) {
                setError("Greška pri učitavanju tipova aktivnosti")
            }
        }
    }

    fun setTitle(title: String) {
        _uiState.update { it.copy(title = title) }
    }

    fun setType(type: String) {
        _uiState.update { it.copy(selectedType = type) }
    }

    fun selectActivityType(activityType: Interest?) {
        _uiState.update {
            it.copy(
                selectedActivityType = activityType,

                selectedUniversity = null,
                selectedFaculty = null,
                selectedStudyLevel = null,
                selectedStudyProgram = null,
                selectedStudyYear = null,
                selectedSubject = null,
                selectedAcademicInterest = null,

                universities = emptyList(),
                faculties = emptyList(),
                studyLevels = emptyList(),
                studyPrograms = emptyList(),
                studyYears = emptyList(),
                subjects = emptyList()
            )
        }

        if (activityType?.name in listOf("Učenje", "Projekat")) {
            loadUniversities()
            loadAcademicInterests()
        }
    }

    private fun loadUniversities() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingUniversities = true) }

            try {
                val universities = universityRepository.getUniversities()
                _uiState.update {
                    it.copy(
                        universities = universities,
                        isLoadingUniversities = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingUniversities = false) }
                setError("Greška pri učitavanju univerziteta")
            }
        }
    }

    fun selectUniversity(university: University?) {
        _uiState.update {
            it.copy(
                selectedUniversity = university,

                selectedFaculty = null,
                selectedStudyLevel = null,
                selectedStudyProgram = null,
                selectedStudyYear = null,
                selectedSubject = null,

                faculties = emptyList(),
                studyLevels = emptyList(),
                studyPrograms = emptyList(),
                studyYears = emptyList(),
                subjects = emptyList()
            )
        }

        university?.id?.let { loadFaculties(it) }
    }

    private fun loadFaculties(universityId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingFaculties = true) }

            try {
                val faculties = facultyRepository.getFacultiesByUniversity(universityId)

                if (_uiState.value.selectedUniversity?.id == universityId) {
                    _uiState.update {
                        it.copy(
                            faculties = faculties,
                            isLoadingFaculties = false
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingFaculties = false) }
                setError("Greška pri učitavanju fakulteta")
            }
        }
    }

    fun selectFaculty(faculty: Faculty?) {
        _uiState.update {
            it.copy(
                selectedFaculty = faculty,

                selectedStudyLevel = null,
                selectedStudyProgram = null,
                selectedStudyYear = null,
                selectedSubject = null,

                studyLevels = emptyList(),
                studyPrograms = emptyList(),
                studyYears = emptyList(),
                subjects = emptyList()
            )
        }

        faculty?.id?.let { loadStudyLevels(it) }
    }

    private fun loadStudyLevels(facultyId: Int) {
        viewModelScope.launch {
            try {
                val levels = studyProgramRepository.getStudyLevelsByFaculty(facultyId)

                if (_uiState.value.selectedFaculty?.id == facultyId) {
                    _uiState.update { it.copy(studyLevels = levels) }
                }
            } catch (e: Exception) {
                setError("Greška pri učitavanju nivoa studija")
            }
        }
    }

    fun selectStudyLevel(level: String) {
        val facultyId = _uiState.value.selectedFaculty?.id ?: return

        _uiState.update {
            it.copy(
                selectedStudyLevel = level,

                selectedStudyProgram = null,
                selectedStudyYear = null,
                selectedSubject = null,

                studyPrograms = emptyList(),
                studyYears = emptyList(),
                subjects = emptyList()
            )
        }

        loadStudyProgramsByLevel(facultyId, level)
    }

    private fun loadStudyProgramsByLevel(facultyId: Int, level: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPrograms = true) }

            try {
                val programs =
                    studyProgramRepository.getStudyProgramsByFacultyAndLevel(facultyId, level)

                if (
                    _uiState.value.selectedFaculty?.id == facultyId &&
                    _uiState.value.selectedStudyLevel == level
                ) {
                    _uiState.update {
                        it.copy(
                            studyPrograms = programs,
                            isLoadingPrograms = false
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingPrograms = false) }
                setError("Greška pri učitavanju studijskih programa")
            }
        }
    }

    fun selectStudyProgram(program: StudyProgram?) {
        _uiState.update {
            it.copy(
                selectedStudyProgram = program,

                selectedStudyYear = null,
                selectedSubject = null,

                studyYears = emptyList(),
                subjects = emptyList()
            )
        }

        program?.id?.let { loadStudyYears(it) }
    }

    private fun loadStudyYears(programId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingYears = true) }

            try {
                val years = subjectRepository.getStudyYearsByProgram(programId)

                if (_uiState.value.selectedStudyProgram?.id == programId) {
                    _uiState.update {
                        it.copy(
                            studyYears = years,
                            isLoadingYears = false
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingYears = false) }
                setError("Greška pri učitavanju godina studija")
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
            _uiState.update { it.copy(isLoadingSubjects = true, subjectError = null) }

            try {
                val subjects =
                    subjectRepository.getSubjectsByProgramAndYear(programId, year)

                if (
                    _uiState.value.selectedStudyProgram?.id == programId &&
                    _uiState.value.selectedStudyYear == year
                ) {
                    _uiState.update {
                        it.copy(
                            subjects = subjects,
                            isLoadingSubjects = false,
                            subjectError =
                                if (subjects.isEmpty())
                                    "Nema predmeta za izabranu godinu"
                                else null
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        subjects = emptyList(),
                        isLoadingSubjects = false,
                        subjectError = "Greška pri učitavanju predmeta"
                    )
                }
            }
        }
    }

    fun selectSubject(subject: Subject?) {
        _uiState.update { it.copy(selectedSubject = subject,selectedAcademicInterest = null) }
    }

    fun isValidUrl(url: String): Boolean {
        return URLUtil.isValidUrl(url)
    }

    private fun validateLocation(isOnline: Boolean, location: String) {
        _isLocationValid.value = if (isOnline && location.isNotBlank()) {
            isValidUrl(location)
        } else {
            true
        }
    }

    fun setLocation(location: String) {
        _uiState.update { it.copy(location = location) }
        val isOnline = _uiState.value.isOnline
        validateLocation(isOnline, location)
    }

    fun setIsOnline(isOnline: Boolean) {
        _uiState.update { it.copy(isOnline = isOnline) }
        val location = _uiState.value.location
        validateLocation(isOnline, location)
    }


    fun setTimeFrom(time: String) {
        _uiState.update { it.copy(timeFrom = time) }
    }

    fun setTimeTo(time: String) {
        _uiState.update { it.copy(timeTo = time) }
    }

    fun setDate(date: String) {
        _uiState.update { it.copy(date = date) }
    }

    fun setParticipantCount(count: Int) {
        _uiState.update { it.copy(participantCount = count) }
    }

    fun selectGender(gender: String) {
        _uiState.update { it.copy(selectedGender = gender) }
    }

    fun selectGroupType(type: String) {
        _uiState.update { state ->
            val count = when (type) {
                "1-na-1" -> 2
                "Mala grupa" -> state.participantCount.coerceIn(3, 5)
                "Velika grupa" -> state.participantCount.coerceAtLeast(6)
                else -> state.participantCount
            }

            state.copy(
                selectedGroupType = type,
                participantCount = count
            )
        }
    }

    fun setUserId(id: Int) {
        _uiState.update { it.copy(userId = id) }
    }

    fun formatTimeToHHmmss(time: String): String {
        return when {
            time.matches(Regex("""\d{2}:\d{2}:\d{2}""")) -> time
            time.matches(Regex("""\d{2}:\d{2}""")) -> "$time:00"
            else -> ""
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun formatDateToISO(date: String): String {
        return try {
            val localDate = java.time.LocalDate.parse(date)
            localDate.toString()
        } catch (e: Exception) {
            ""
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun createMeeting(
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit
    ) {
        val ui = _uiState.value

        clearError()

        if (ui.title.isBlank()) return onError("Naziv sastanka je obavezan")
        if (ui.selectedType.isBlank()) return onError("Izaberi tip sastanka")
        if (ui.selectedActivityType == null) return onError("Izaberi tip aktivnosti")
        if (ui.selectedGroupType.isNullOrBlank()) return onError("Izaberi tip grupe")
        if (ui.selectedGender.isBlank()) return onError("Izaberi pol")

        if (ui.selectedActivityType.name in listOf("Učenje", "Projekat")) {
            if (ui.selectedUniversity == null) return onError("Izaberi univerzitet")
            if (ui.selectedFaculty == null) return onError("Izaberi fakultet")
            if (ui.selectedStudyLevel == null) return onError("Izaberi nivo studija")
            if (ui.selectedStudyProgram == null) return onError("Izaberi studijski program")
            if (ui.selectedStudyYear == null) return onError("Izaberi godinu studija")
            if (ui.selectedSubject == null) return onError("Izaberi predmet")
        }

        if (!ui.isOnline && ui.location.isBlank())
            return onError("Lokacija je obavezna")

        if (ui.isOnline) {
            if (ui.location.isBlank()) return onError("Link sastanka je obavezan")
            if (!isValidUrl(ui.location)) return onError("Uneti link nije validan")
        }

        val count = ui.participantCount
        when (ui.selectedGroupType) {
            "1-na-1" -> if (count != 2) return onError("Broj učesnika za 1-na-1 mora biti 2")
            "Mala grupa" -> if (count !in 2..5) return onError("Broj učesnika za malu grupu mora biti između 2 i 5")
            "Velika grupa" -> if (count < 6) return onError("Broj učesnika za veliku grupu mora biti najmanje 6")
        }

        val formattedTimeFrom = formatTimeToHHmmss(ui.timeFrom)
        val formattedTimeTo = formatTimeToHHmmss(ui.timeTo)
        val formattedDate = formatDateToISO(ui.date)

        if (formattedTimeFrom.isEmpty() || formattedTimeTo.isEmpty()) {
            return onError("Vreme nije u ispravnom formatu")
        }
        if (formattedDate.isEmpty()) {
            return onError("Datum nije u ispravnom formatu")
        }

        val request = MeetingCreateRequest(
            title = ui.title,
            activityTypeId = ui.selectedActivityType.id,
            subjectId = ui.selectedSubject?.id,
            gender = ui.selectedGender,
            timeFrom = formattedTimeFrom,
            timeTo = formattedTimeTo,
            date = formattedDate,
            location = ui.location,
            groupType = ui.selectedGroupType ?: "1-na-1",
            participantCount = ui.participantCount,
            type = ui.selectedType,
            userId = ui.userId
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val response = meetingRepository.createMeeting(request)

                _uiState.update { it.copy(isLoading = false) }

                if (response.isSuccessful) {
                    val meetingId = response.body()
                    if (meetingId != null) {
                        onSuccess(meetingId)
                    } else {
                        onError("Greška: Server nije vratio ID sastanka")
                    }
                } else {
                    onError("Greška ${response.code()}: ${response.message()}")
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false) }
                onError("Greška pri komunikaciji sa serverom")
            }
        }
    }

    private fun loadAcademicInterests() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAcademicInterests = true) }
            try {
                val allInterests = interestRepository.getInterests()

                val academic = allInterests.filter { it.interestCategoryId == 1 }

                _uiState.update {
                    it.copy(
                        academicInterests = academic,
                        isLoadingAcademicInterests = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingAcademicInterests = false) }
                setError("Greška pri učitavanju oblasti interesovanja")
            }
        }
    }

    fun selectAcademicInterest(interest: Interest?) {
        _uiState.update { it.copy(selectedAcademicInterest = interest) }
    }

    fun resetForm() {
        _uiState.update {
            CreateMeetingUiState(
                userId = tokenManager.getUserId()
            )
        }
        _isLocationValid.value = true
        loadActivityTypes()
    }
}