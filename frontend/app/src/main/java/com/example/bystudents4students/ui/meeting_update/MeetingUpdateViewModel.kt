package com.example.bystudents4students.ui.meeting_update

import android.util.Log
import android.webkit.URLUtil
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.data.model.MeetingUpdateDto
import com.example.bystudents4students.data.repository.InterestRepository
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.data.repository.NotificationRepository
import com.example.bystudents4students.data.repository.SubjectRepository
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UpdateMeetingViewModel @Inject constructor(
    private val repository: MeetingRepository,
    private val subjectRepository: SubjectRepository,
    private val interestRepository: InterestRepository,
    private val notificationRepository: NotificationRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MeetingUpdateUiState())
    val uiState: StateFlow<MeetingUpdateUiState> = _uiState

    private val _isLocationValid = MutableStateFlow(true)
    val isLocationValid: StateFlow<Boolean> = _isLocationValid

    val currentUserId: Int = tokenManager.getUserId()

    fun loadMeeting(meetingId: Int) {
        if (_uiState.value.id == meetingId) {
            Log.d("UpdateMeetingVM", "Podaci već učitani, preskačem load iz baze da sačuvam promene.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val meetingResult = repository.getMeetingById(meetingId)
            if (meetingResult.isSuccess) {
                val meeting = meetingResult.getOrNull()
                if (meeting != null) {
                    val activityTypeId = meeting.activityTypeId
                    val subjectId = meeting.subjectId

                    val interestName = activityTypeId.let {
                        interestRepository.getInterestById(it).getOrNull()?.name ?: ""
                    }

                    val subjectResult = subjectId?.let { subjectRepository.getSubjectById(it) }
                    val subject = subjectResult?.getOrNull()

                    val location = meeting.location
                    val isOnline = isValidUrl(location)

                    _uiState.value = _uiState.value.copy(
                        id = meeting.id,
                        title = meeting.title,
                        gender = meeting.gender,
                        date = meeting.date,
                        timeFrom = meeting.timeFrom,
                        timeTo = meeting.timeTo,
                        location = location,
                        isOnline = isOnline,
                        type = meeting.type,
                        groupType = meeting.groupType,
                        participantCount = meeting.participantCount,
                        activityTypeName = interestName,
                        subjectName = subject?.name ?: "",
                        isLoading = false,
                        errors = emptyMap(),
                        adminUserId = meeting.userId,
                        activityTypeId = meeting.activityTypeId
                    )
                    Log.d("UpdateMeetingVM", "Loaded meeting: activityTypeId=${activityTypeId}, interestId=${subjectId}, participantCount=${meeting.participantCount}")

                    validateLocation(isOnline, location)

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
        clearErrorIfValid("title", newTitle.isNotBlank())
    }

    fun onDateChange(newDate: String) {
        _uiState.value = _uiState.value.copy(date = newDate)
        clearErrorIfValid("date", newDate.isNotBlank())
    }

    fun onTimeFromChange(newTimeFrom: String) {
        _uiState.value = _uiState.value.copy(timeFrom = newTimeFrom)
        clearErrorIfValid("timeFrom", newTimeFrom.isNotBlank())
    }

    fun onTimeToChange(newTimeTo: String) {
        _uiState.value = _uiState.value.copy(timeTo = newTimeTo)
        clearErrorIfValid("timeTo", newTimeTo.isNotBlank())
    }

    fun getFormattedTimeForDisplay(time: String): String {
        return if (time.length == 8 && time.endsWith(":00")) {
            time.substring(0, 5)
        } else {
            time
        }
    }

    fun isValidUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        return URLUtil.isValidUrl(url)
    }

    private fun validateLocation(isOnline: Boolean, location: String?) {
        _isLocationValid.value = if (isOnline && !location.isNullOrBlank()) {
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

    fun onTypeChange(newType: String) {
        _uiState.value = _uiState.value.copy(type = newType)
        clearErrorIfValid("type", newType.isNotBlank())
    }

    fun onGroupTypeChange(newGroupType: String) {
        val participantCount = when (newGroupType) {
            "1-na-1" -> 2
            "Mala grupa" -> _uiState.value.participantCount.coerceIn(3, 5)
            "Velika grupa" -> _uiState.value.participantCount.coerceIn(6, 50)
            else -> _uiState.value.participantCount
        }
        _uiState.value = _uiState.value.copy(
            groupType = newGroupType,
            participantCount = participantCount
        )
        clearErrorIfValid("groupType", newGroupType.isNotBlank())
    }

    fun onParticipantCountChange(newCount: Int) {
        val groupType = _uiState.value.groupType
        val count = when (groupType) {
            "1-na-1" -> 2
            "Mala grupa" -> newCount.coerceIn(3, 5)
            "Velika grupa" -> newCount.coerceIn(6, 50)
            else -> newCount
        }
        _uiState.value = _uiState.value.copy(participantCount = count)
    }

    fun onGenderChange(newGender: String) {
        _uiState.value = _uiState.value.copy(gender = newGender)
        clearErrorIfValid("gender", newGender.isNotBlank())
    }

    private fun clearErrorIfValid(field: String, isValid: Boolean) {
        if (!isValid) return
        val newErrors = _uiState.value.errors.toMutableMap()
        if (newErrors.containsKey(field)) {
            newErrors.remove(field)
            _uiState.value = _uiState.value.copy(errors = newErrors)
        }
    }

    fun validate(): Boolean {
        val s = _uiState.value
        val errors = mutableMapOf<String, String>()

        if (s.title.isBlank()) {
            errors["title"] = "Naslov je obavezan"
        }
        if (s.date.isBlank()) {
            errors["date"] = "Datum je obavezan"
        }
        if (s.timeFrom.isBlank()) {
            errors["timeFrom"] = "Vreme početka je obavezno"
        }
        if (s.timeTo.isBlank()) {
            errors["timeTo"] = "Vreme kraja je obavezno"
        }
        if (!s.isOnline && (s.location == null || s.location.isBlank())) {
            errors["location"] = "Lokacija je obavezna ako sastanak nije online"
        }
        if (s.type.isBlank()) {
            errors["type"] = "Tip sastanka je obavezan"
        }
        if (s.groupType.isBlank()) {
            errors["groupType"] = "Tip grupe je obavezan"
        }
        if (s.gender.isBlank()) {
            errors["gender"] = "Pol je obavezan"
        }

        _uiState.value = s.copy(errors = errors)
        return errors.isEmpty()
    }

    fun loadParticipants(meetingId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isParticipantsLoading = true,
                participantError = null
            )

            val result = repository.getMeetingParticipants(meetingId)

            _uiState.value = if (result.isSuccess) {
                _uiState.value.copy(
                    participants = result.getOrNull() ?: emptyList(),
                    isParticipantsLoading = false
                )
            } else {
                _uiState.value.copy(
                    isParticipantsLoading = false,
                    participantError = "Greška pri učitavanju učesnika"
                )
            }
        }
    }

    fun loadRequests(meetingId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isRequestsLoading = true,
                requestError = null
            )

            val result = repository.getMeetingRequests(meetingId)

            _uiState.value = if (result.isSuccess) {
                _uiState.value.copy(
                    requests = result.getOrNull() ?: emptyList(),
                    isRequestsLoading = false
                )
            } else {
                _uiState.value.copy(
                    isRequestsLoading = false,
                    requestError = "Greška pri učitavanju zahteva"
                )
            }
        }
    }

    fun removeParticipant(meetingId: Int, userId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, successMessage = null)

            val result = repository.removeParticipant(meetingId, userId)

            if (result.isSuccess) {
                val updatedList = _uiState.value.participants.filterNot { it.userId == userId }
                _uiState.value = _uiState.value.copy(
                    participants = updatedList,
                    isLoading = false,
                    successMessage = "Učesnik uspešno uklonjen"
                )
                Log.i("UpdateMeetingVM", "Participant $userId removed successfully from meeting $meetingId")
            } else {
                val exception = result.exceptionOrNull()
                val errorMsg = when (exception) {
                    null -> "Nepoznata greška pri brisanju učesnika"
                    else -> {
                        "Greška: ${exception::class.simpleName} - ${exception.message}"
                    }
                }

                Log.e("UpdateMeetingVM", "Failed to remove participant $userId from meeting $meetingId", exception)

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = errorMsg
                )
            }
        }
    }

    fun removeRequest(meetingId: Int, userId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, successMessage = null)

            val result = repository.removeRequest(meetingId, userId)

            if (result.isSuccess) {
                val updatedList = _uiState.value.requests.filterNot { it.userId == userId }
                _uiState.value = _uiState.value.copy(
                    requests = updatedList,
                    isLoading = false,
                    successMessage = "Zahtev uspešno uklonjen"
                )
                Log.i("UpdateMeetingVM", "Request $userId removed successfully from meeting $meetingId")
            } else {
                val exception = result.exceptionOrNull()
                val errorMsg = when (exception) {
                    null -> "Nepoznata greška pri brisanju zahteva"
                    else -> {
                        "Greška: ${exception::class.simpleName} - ${exception.message}"
                    }
                }

                Log.e("UpdateMeetingVM", "Failed to remove request $userId from meeting $meetingId", exception)

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = errorMsg
                )
            }
        }
    }

    fun updateMeeting(onSuccess: () -> Unit) {
        if (!validate()) return

        val s = _uiState.value
        viewModelScope.launch {
            _uiState.value = s.copy(isLoading = true, errorMessage = null, successMessage = null)

            val timeFromFormatted = if (s.timeFrom.length == 5) s.timeFrom + ":00" else s.timeFrom
            val timeToFormatted = if (s.timeTo.length == 5) s.timeTo + ":00" else s.timeTo

            val dto = MeetingUpdateDto(
                id = s.id,
                title = s.title,
                gender = s.gender,
                timeFrom = timeFromFormatted,
                timeTo = timeToFormatted,
                date = s.date,
                location = s.location,
                isOnline = s.isOnline,
                groupType = s.groupType,
                participantCount = s.participantCount,
                type = s.type
            )

            val result = repository.updateMeeting(s.id, dto)

            if (result.isSuccess) {
                _uiState.value = s.copy(isLoading = false, successMessage = "Sastanak uspešno ažuriran")
                onSuccess()
            } else {
                _uiState.value = s.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message ?: "Greška pri ažuriranju"
                )
            }
        }
    }

    fun deleteNotificationOnly(meetingId: Int, userId: Int) {
        viewModelScope.launch {
            val result = notificationRepository.deleteRequestNotification(meetingId, userId)

            if (result.isSuccess) {
                Log.d("UpdateMeetingVM", "Notifikacija za meeting $meetingId i korisnika $userId uspešno obrisana.")
            } else {
                val error = result.exceptionOrNull()?.message
                Log.e("UpdateMeetingVM", "Neuspešno brisanje notifikacije: $error")
            }
        }
    }
}