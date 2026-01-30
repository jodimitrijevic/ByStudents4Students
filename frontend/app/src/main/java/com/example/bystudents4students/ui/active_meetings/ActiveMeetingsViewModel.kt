package com.example.bystudents4students.ui.active_meetings

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.data.model.ActiveMeeting
import com.example.bystudents4students.data.repository.InterestRepository
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.data.repository.SubjectRepository
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class ActiveMeetingsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val meetingRepository: MeetingRepository,
    private val interestRepository: InterestRepository,
    private val subjectRepository: SubjectRepository,
    tokenManager: TokenManager,
) : ViewModel() {

    val currentUserId: Int = tokenManager.getUserId()

    private val _uiState = MutableStateFlow(ActiveMeetingsUiState(isLoading = true))
    val uiState: StateFlow<ActiveMeetingsUiState> = _uiState.asStateFlow()

    val filteredMeetings: StateFlow<List<ActiveMeeting>> = _uiState.map { state ->
        state.allMeetings.filter { meeting ->
            when (state.selectedType) {
                MeetingType.PRIVATE -> meeting.isPrivate
                MeetingType.PUBLIC -> !meeting.isPrivate
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadActiveMeetings()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun loadActiveMeetings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val meetingsDto = meetingRepository.getActiveMeetings(currentUserId)

                val activeMeetings = meetingsDto.map { dto ->
                    val interestName = interestRepository.getInterestById(dto.activityTypeId)
                        .getOrNull()?.name ?: "Nepoznat tip aktivnosti"

                    val subjectName = dto.subjectId?.let {
                        subjectRepository.getSubjectById(it).getOrNull()?.name
                    }

                    val participants = meetingRepository.getMeetingParticipants(dto.id)
                        .getOrNull() ?: emptyList()

                    val adminUser = userRepository.getUserProfile(dto.userId)

                    val isPrivate = dto.type.equals("Privatni sastanak", ignoreCase = true)

                    ActiveMeeting(
                        id = dto.id,
                        title = dto.title,
                        activityTypeId = dto.activityTypeId,
                        activityTypeName = interestName,
                        type = dto.type,
                        subjectId = dto.subjectId,
                        subjectName = subjectName,
                        gender = dto.gender,
                        location = dto.location,
                        date = dto.date,
                        timeFrom = dto.timeFrom,
                        timeTo = dto.timeTo,
                        groupType = dto.groupType,
                        participantCount = dto.participantCount,
                        userId = dto.userId,
                        admin = adminUser,
                        participants = participants,
                        isPrivate = isPrivate
                    )
                }.let { list ->
                    sortMeetingsByDateTime(list)
                }

                _uiState.update {
                    it.copy(
                        allMeetings = activeMeetings,
                        isLoading = false,
                        selectedType = MeetingType.PRIVATE
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Greška pri učitavanju aktivnih sastanaka: ${e.message}"
                    )
                }
            }
        }
    }

    fun onTypeSelected(type: MeetingType) {
        _uiState.update { it.copy(selectedType = type) }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun sortMeetingsByDateTime(meetings: List<ActiveMeeting>): List<ActiveMeeting> {
        return meetings.sortedWith(compareBy(
            { LocalDate.parse(it.date) },
            { LocalTime.parse(it.timeFrom) }
        ))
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

     fun loadBlockedUsers() {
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
}