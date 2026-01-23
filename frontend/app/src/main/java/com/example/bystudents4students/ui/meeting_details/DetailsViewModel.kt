package com.example.bystudents4students.ui.meeting_details

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.data.model.MeetingParticipantDto
import com.example.bystudents4students.data.model.MeetingViewDto
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.data.repository.InterestRepository
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.data.repository.NotificationRepository
import com.example.bystudents4students.data.repository.SubjectRepository
import com.example.bystudents4students.data.repository.UserRepository
import com.example.bystudents4students.ui.meeting_update.MeetingUpdateUiState
import com.example.bystudents4students.ui.navigation.MEETING_ID_ARG
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val meetingRepository: MeetingRepository,
    private val interestRepository: InterestRepository,
    private val subjectRepository: SubjectRepository,
    private val userRepository: UserRepository,
    private val tokenManager: TokenManager,
    private val notificationRepository: NotificationRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailsUiState())
    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()

    private val meetingId: Int = checkNotNull(savedStateHandle[MEETING_ID_ARG])
    val currentUserId: Int = tokenManager.getUserId()

    private val _meeting = MutableStateFlow<MeetingViewDto?>(null)
    val meeting: StateFlow<MeetingViewDto?> = _meeting.asStateFlow()

    private val _adminProfile = MutableStateFlow<UserProfile?>(null)
    val adminProfile: StateFlow<UserProfile?> = _adminProfile.asStateFlow()

    private val _participants = MutableStateFlow<List<MeetingParticipantDto>>(emptyList())
    val participants: StateFlow<List<MeetingParticipantDto>> = _participants.asStateFlow()

    private val _interestName = MutableStateFlow<String?>(null)
    val interestName: StateFlow<String?> = _interestName.asStateFlow()

    private val _subjectName = MutableStateFlow<String?>(null)
    val subjectName: StateFlow<String?> = _subjectName.asStateFlow()

    private val _canEdit = MutableStateFlow(false)
    val canEdit: StateFlow<Boolean> = _canEdit.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isMember = MutableStateFlow(false)
    val isMember: StateFlow<Boolean> = _isMember.asStateFlow()

    private val _isFinished = MutableStateFlow(false)
    val isFinished: StateFlow<Boolean> = _isFinished.asStateFlow()

    init {
        loadMeetingDetails()
    }

     fun loadMeetingDetails() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val meetingDetails = meetingRepository.getMeetingDetails(meetingId)
                Log.d("DetailsViewModel", "Detalji sastanka: $meetingDetails")
                _meeting.value = meetingDetails

                checkIfMeetingFinished(meetingDetails)

                val membershipCheck = meetingRepository.isUserMember(meetingId)
                _isMember.value = membershipCheck.getOrDefault(false)

                val admin = userRepository.getUserProfile(meetingDetails.userId)
                _adminProfile.value = admin

                val participantsResult = meetingRepository.getMeetingParticipants(meetingId).getOrNull() ?: emptyList()
               // val filteredParticipants = participantsResult.filter { it.userId != meetingDetails.userId }
               // _participants.value = filteredParticipants

                _uiState.value = _uiState.value.copy(
                    participants = participantsResult,
                    error = null)

                val interestResult = interestRepository.getInterestById(meetingDetails.activityTypeId)
                _interestName.value = interestResult.getOrNull()?.name ?: "Nepoznat tip aktivnosti"

                if (_interestName.value == "Učenje" || _interestName.value == "Projekat") {
                    meetingDetails.subjectId?.let {
                        val subjectResult = subjectRepository.getSubjectById(it)
                        _subjectName.value = subjectResult.getOrNull()?.name
                    }
                } else {
                    _subjectName.value = null
                }

                val currentUserId = tokenManager.getUserId()
                _canEdit.value = (meetingDetails.userId == currentUserId)
                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = "Greška pri učitavanju detalja: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun leaveMeeting(
        meetingId: Int,
        userId: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                meetingRepository.removeParticipant(meetingId, userId)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Greška pri napuštanju sastanka")
            }
        }
    }

    fun joinMeeting(onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = meetingRepository.joinPublicMeeting(meetingId)
            _isLoading.value = false

            result.onSuccess {
                _isMember.value = true
                loadMeetingDetails()
                onSuccess()
            }.onFailure {
                onError(it.message ?: "Greška pri prijavi")
            }
        }
    }

    private fun checkIfMeetingFinished(meeting: MeetingViewDto) {
        try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
            val meetingDateTimeStr = "${meeting.date} ${meeting.timeTo}"
            val meetingDate = sdf.parse(meetingDateTimeStr)
            val currentDate = java.util.Date()

            _isFinished.value = meetingDate?.before(currentDate) ?: false
        } catch (e: Exception) {
            _isFinished.value = false
        }
    }

    fun deleteNotification(notificationId: Int) {
        viewModelScope.launch {
            if (notificationId != -1) {
                notificationRepository.deleteNotification(notificationId)
                    .onSuccess {
                        android.util.Log.d("DetailsVM", "Notifikacija $notificationId obrisana")
                    }
                    .onFailure {
                        android.util.Log.e("DetailsVM", "Greška pri brisanju: ${it.message}")
                    }
            }
        }
    }

    fun rejectInvitation(meetingId: Int, notificationId: Int, onSuccess: () -> Unit) {
        Log.d("PROVERA_ID", "MeetingId: $meetingId, NotificationId: $notificationId")
        viewModelScope.launch {
            try{
                meetingRepository.removeRequest(meetingId, currentUserId)

                if (notificationId != -1) {
                    notificationRepository.deleteNotification(notificationId)
                        .onSuccess {
                            Log.d("DetailsVM", "Notifikacija $notificationId uspešno obrisana")
                        }
                        .onFailure {
                            Log.e("DetailsVM", "Greška pri brisanju notifikacije: ${it.message}")
                        }
                }
                onSuccess()
            }
            catch (e: Exception)
            {
                Log.e("DetailsVM", "Opšta greška u rejectInvitation: ${e.message}")
                onSuccess()
            }
        }
    }

    fun acceptInvitation(
        meetingId: Int,
        notificationId: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            Log.d("DetailsVM", "Accepting invitation for meetingId: $meetingId")
                val meetingDetail = meetingRepository.getMeetingDetails(meetingId)
                if(meetingDetail.type == "Javni sastanak")
                {
                    meetingRepository.joinPublicMeeting(meetingId)
                        .onSuccess {
                            if (notificationId != -1) {
                                notificationRepository.deleteNotification(notificationId)
                                    .onSuccess { Log.d("DetailsVM", "Notifikacija obrisana nakon prihvatanja") }
                                    .onFailure { Log.e("DetailsVM", "Greška pri brisanju nakon prihvatanja") }
                            }
                            meetingRepository.removeRequest(meetingId, currentUserId)
                            loadMeetingDetails()
                            onSuccess()
                        }
                        .onFailure { error ->
                            onError(error.message ?: "Greška pri ulasku na sastanak")
                        }
                }
                else {
                    meetingRepository.joinPrivateMeeting(meetingId)
                        .onSuccess {
                            if (notificationId != -1) {
                                notificationRepository.deleteNotification(notificationId)
                                    .onSuccess {
                                        Log.d(
                                            "DetailsVM",
                                            "Notifikacija obrisana nakon prihvatanja"
                                        )
                                    }
                                    .onFailure {
                                        Log.e(
                                            "DetailsVM",
                                            "Greška pri brisanju nakon prihvatanja"
                                        )
                                    }
                            }
                            meetingRepository.removeRequest(meetingId, currentUserId)
                            loadMeetingDetails()
                            onSuccess()
                        }
                        .onFailure { error ->
                            onError(error.message ?: "Greška pri ulasku na sastanak")
                        }
                }

        }
    }
}