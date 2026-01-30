package com.example.bystudents4students.ui.meeting_details

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import kotlinx.coroutines.flow.update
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

    init {
        refreshMeetingDetails()
    }

    var isAdminBanned by mutableStateOf(false)
        private set

    fun checkAdminStatus(adminId: Int?) {
        if (adminId == null) return

        viewModelScope.launch {
            val result = userRepository.isUserBanned(adminId)
            result.onSuccess { banned ->
                isAdminBanned = banned
            }.onFailure {
                isAdminBanned = false
            }
        }
    }

    private fun loadBlockedUsers() {
        viewModelScope.launch {
            try {
                val result = userRepository.getBlockedUsers(currentUserId)
                result.onSuccess { blockedUsers ->
                    _uiState.update { it.copy(blockedUserIds = blockedUsers.map { user -> user.id }.toSet()) }
                }
            } catch (e: Exception) {
                Log.e("DetailsViewModel", "Greška pri učitavanju blokiranih: ${e.message}")
            }
        }
    }

    fun loadMeetingDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, leaveError = null) }

            try {
                val meetingDetails = meetingRepository.getMeetingDetails(meetingId)
                Log.d("DetailsViewModel", "Detalji sastanka: $meetingDetails")

                val membershipCheck = meetingRepository.isUserMember(meetingId)
                val isMember = membershipCheck.getOrDefault(false)

                val admin = userRepository.getUserProfile(meetingDetails.userId)

                val participantsResult = meetingRepository.getMeetingParticipants(meetingId).getOrNull() ?: emptyList()

                val interestResult = interestRepository.getInterestById(meetingDetails.activityTypeId)
                val interestName = interestResult.getOrNull()?.name ?: "Nepoznat tip aktivnosti"

                val subjectName = if (interestName == "Učenje" || interestName == "Projekat") {
                    meetingDetails.subjectId?.let {
                        subjectRepository.getSubjectById(it).getOrNull()?.name
                    }
                } else null

                val canEdit = meetingDetails.userId == currentUserId
                val isFinished = checkIfMeetingFinished(meetingDetails)

                _uiState.update {
                    it.copy(
                        meeting = meetingDetails,
                        admin = admin,
                        participants = participantsResult,
                        interestName = interestName,
                        subjectName = subjectName,
                        canEdit = canEdit,
                        isMember = isMember,
                        isFinished = isFinished,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = "Greška pri učitavanju detalja: ${e.message}",
                        isLoading = false
                    )
                }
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
        val currentMeeting = _uiState.value.meeting

        if (currentMeeting != null && checkIfMeetingFinished(currentMeeting)) {
            _uiState.update { it.copy(isFinished = true) }
            //onError("Sastanak je završen, prijava više nije moguća.")
            loadMeetingDetails()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = meetingRepository.joinPublicMeeting(meetingId)
            _uiState.update { it.copy(isLoading = false) }

            result.onSuccess {
                _uiState.update { it.copy(isMember = true) }
                loadMeetingDetails()
                onSuccess()
            }.onFailure {
                onError(it.message ?: "Greška pri prijavi")
            }
        }
    }

    private fun checkIfMeetingFinished(meeting: MeetingViewDto): Boolean {
        return try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
            val meetingDateTimeStr = "${meeting.date} ${meeting.timeTo}"
            val meetingDate = sdf.parse(meetingDateTimeStr)
            val currentDate = java.util.Date()
            meetingDate?.before(currentDate) ?: false
        } catch (e: Exception) {
            false
        }
    }

    fun deleteNotification(notificationId: Int) {
        if (notificationId == -1) return

        viewModelScope.launch {
            try {
                notificationRepository.deleteNotification(notificationId)
                    .onSuccess {
                        android.util.Log.d("DetailsVM", "Notifikacija $notificationId obrisana")
                    }
                    .onFailure {
                        android.util.Log.e("DetailsVM", "Greška pri brisanju: ${it.message}")
                    }
            } catch (e: Exception) {
                Log.e("DetailsVM", "Neočekivana greška pri brisanju notifikacije: ${e.message}")
            }
        }
    }

    fun rejectInvitation(meetingId: Int, notificationId: Int, onSuccess: () -> Unit) {
        Log.d("PROVERA_ID", "MeetingId: $meetingId, NotificationId: $notificationId")
        val isFinished = _uiState.value.isFinished
        viewModelScope.launch {
            try{
                if (!isFinished) {
                    meetingRepository.removeRequest(meetingId, currentUserId)
                }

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

//    fun clearLeaveError() {
//        _uiState.update { currentState ->
//            currentState.copy(leaveError = null)
//        }
//    }

    fun setLeaveError(message: String?) {
        _uiState.update { it.copy(leaveError = message) }
    }

    fun clearLeaveError() {
        _uiState.update { it.copy(leaveError = null) }
    }
    fun acceptInvitation(
        meetingId: Int,
        notificationId: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        Log.d("DEBUG_FLOW", "1. Pozvana funkcija acceptInvitation. MeetingId: $meetingId, NotifId: $notificationId")
        val currentMeeting = _uiState.value.meeting
        _uiState.update { it.copy(leaveError = null) }
        Log.d("DEBUG_FLOW", "2. leaveError resetovan na null")
        if (currentMeeting != null && checkIfMeetingFinished(currentMeeting)) {
            Log.d("DEBUG_FLOW", "2. leaveError resetovan na null")
            deleteNotification(notificationId)
            _uiState.update { it.copy(isFinished = true) }
            //onError("Sastanak je završen.")
            loadMeetingDetails()
            onSuccess()
            return
        }

        viewModelScope.launch {
            Log.d("DEBUG_FLOW", "4. Pokretanje mrežnog zahteva: joinPrivateMeeting($meetingId)")
                    meetingRepository.joinPrivateMeeting(meetingId)
                        .onSuccess {
                            Log.d("DEBUG_FLOW", "5. SERVER SUCCESS: Uspešno pridružen privatnom sastanku")
                            if (notificationId != -1) {
                                Log.d("DEBUG_FLOW", "6. Brisanje notifikacije...")
                                notificationRepository.deleteNotification(notificationId)
                                    .onSuccess {
                                        Log.d("DEBUG_FLOW", "7. Notifikacija obrisana")
                                    }
                                    .onFailure { exception ->
                                        onError(exception.message ?: "Došlo je do greške")
                                        Log.e("DEBUG_FLOW", "7. GREŠKA pri brisanju noti")
                                    }
                            }
                            meetingRepository.removeRequest(meetingId, currentUserId)
                            Log.d("DEBUG_FLOW", "8. Zahtev uklonjen iz baze, osvežavam detalje")
                            loadMeetingDetails()
                            onSuccess()
                        }
                        .onFailure { error ->
                            val errorMessage = error.message ?: "Greška pri ulasku na sastanak"
                            Log.e("DEBUG_FLOW", "5. SERVER FAILURE: Poruka sa servera: $errorMessage")
                            if (errorMessage.contains("opozvan poziv", ignoreCase = true)) {
                                Log.w("DEBUG_FLOW", "!!! DETEKTOVAN OPOZVAN POZIV !!!")
                                if (notificationId != -1) {
                                    Log.d("DEBUG_FLOW", "Brisanje nevažeće notifikacije...")
                                    deleteNotification(notificationId)
                                }
                                Log.d("DEBUG_FLOW", "Pozivam loadMeetingDetails da osvežim stanje")
                                loadMeetingDetails()
                            }
                            _uiState.update { it.copy(leaveError = errorMessage) }
                            Log.d("DEBUG_FLOW", "6. leaveError postavljen u uiState: $errorMessage")
                            onError(errorMessage)
                        }
        }
    }

    fun refreshMeetingDetails() {
        loadMeetingDetails()
        loadBlockedUsers()
        loadUsersWhoBlockedMe()
    }

    fun loadUsersWhoBlockedMe() {
        viewModelScope.launch {
            userRepository.getUsersWhoBlockedMe(currentUserId)
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(
                            usersWhoBlockedMeIds = list.map { it.id }.toSet()
                        )
                    }
                }
        }
    }
}