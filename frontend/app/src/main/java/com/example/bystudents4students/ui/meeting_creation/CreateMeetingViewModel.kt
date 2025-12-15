package com.example.bystudents4students.ui.meeting_creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MeetingCreateRequest
import com.example.bystudents4students.data.model.Subject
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
        _uiState.value = _uiState.value.copy(selectedActivityType = activityType, selectedSubject = null)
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