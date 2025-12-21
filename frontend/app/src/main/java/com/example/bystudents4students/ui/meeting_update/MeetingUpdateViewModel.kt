package com.example.bystudents4students.ui.meeting_update

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.MeetingUpdateDto
import com.example.bystudents4students.data.model.MeetingUpdateResponse
import com.example.bystudents4students.data.repository.MeetingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UpdateMeetingViewModel @Inject constructor(
    private val repository: MeetingRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MeetingUpdateUiState())
    val uiState: StateFlow<MeetingUpdateUiState> = _uiState

    fun loadMeeting(meetingId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val meetingResult = repository.getMeetingById(meetingId)
            if (meetingResult.isSuccess) {
                val meeting = meetingResult.getOrNull()
                if (meeting != null) {
                    val activityTypeId = meeting.activityTypeId
                    val subjectId = meeting.subjectId

                    Log.d("UpdateMeetingVM", "Loaded meeting with activityTypeId=$activityTypeId and subjectId=$subjectId")

                    val interestName = activityTypeId?.let {
                        repository.getInterestById(it).getOrNull()?.name ?: ""
                    } ?: ""

                    val subjectResult = subjectId?.let { repository.getSubjectById(it) }
                    val subject = subjectResult?.getOrNull()

                    _uiState.value = _uiState.value.copy(
                        id = meeting.id,
                        title = meeting.title,
                        gender = meeting.gender,
                        date = meeting.date,
                        timeFrom = meeting.timeFrom,
                        timeTo = meeting.timeTo,
                        location = meeting.location,
                        isOnline = meeting.location.isNullOrEmpty(),
                        type = meeting.type,
                        groupType = meeting.groupType,
                        participantCount = meeting.participantCount,
                        activityTypeName = interestName,
                        subjectName = subject?.name ?: "",
                        isLoading = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Sastanak nije pronađen",
                        isLoading = false
                    )
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    errorMessage = meetingResult.exceptionOrNull()?.message ?: "Greška pri učitavanju sastanka",
                    isLoading = false
                )
            }
        }
    }

    fun onTitleChange(newTitle: String) {
        _uiState.value = _uiState.value.copy(title = newTitle)
    }

    fun onDateChange(newDate: String) {
        _uiState.value = _uiState.value.copy(date = newDate)
    }

    fun onTimeFromChange(newTimeFrom: String) {
        _uiState.value = _uiState.value.copy(timeFrom = newTimeFrom)
    }

    fun onTimeToChange(newTimeTo: String) {
        _uiState.value = _uiState.value.copy(timeTo = newTimeTo)
    }

    fun onLocationChange(newLocation: String) {
        _uiState.value = _uiState.value.copy(location = newLocation, isOnline = newLocation.isEmpty())
    }

    fun onIsOnlineChange(newIsOnline: Boolean) {
        _uiState.value = _uiState.value.copy(
            isOnline = newIsOnline,
            location = if (newIsOnline) "" else _uiState.value.location ?: ""
        )
    }

    fun onTypeChange(newType: String) {
        _uiState.value = _uiState.value.copy(type = newType)
    }

    fun onGroupTypeChange(newGroupType: String) {
        _uiState.value = _uiState.value.copy(groupType = newGroupType)
    }

    fun onParticipantCountChange(newCount: Int) {
        _uiState.value = _uiState.value.copy(participantCount = newCount)
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }

    fun updateMeeting() {
        val s = _uiState.value
        Log.d("UpdateMeetingVM", "updateMeeting() called with id=${s.id}")

        viewModelScope.launch {
            _uiState.value = s.copy(isLoading = true, errorMessage = null, successMessage = null)

            val timeFromFormatted = if (s.timeFrom.length == 5) s.timeFrom + ":00" else s.timeFrom
            val timeToFormatted = if (s.timeTo.length == 5) s.timeTo + ":00" else s.timeTo

            val dateFormatted = s.date

            val dto = MeetingUpdateDto(
                id = s.id,
                title = s.title,
                gender = s.gender,
                timeFrom = timeFromFormatted,
                timeTo = timeToFormatted,
                date = dateFormatted,
                location = s.location ?: "",
                isOnline = s.isOnline,
                groupType = s.groupType,
                participantCount = s.participantCount,
                type = s.type
            )

            val result = repository.updateMeeting(s.id, dto)

            _uiState.value = if (result.isSuccess) {
                s.copy(isLoading = false, successMessage = "Sastanak uspešno ažuriran")
            } else {
                s.copy(isLoading = false, errorMessage = result.exceptionOrNull()?.message ?: "Greška pri ažuriranju")
            }
        }
    }
}