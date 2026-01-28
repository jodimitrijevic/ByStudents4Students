package com.example.bystudents4students.ui.map

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.data.model.FilterRequest
import com.example.bystudents4students.data.model.Map.NearbyUser
import com.example.bystudents4students.data.model.Map.NearbyUsersRequest
import com.example.bystudents4students.data.model.appNotification.MeetingInvitationDto
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.data.repository.NotificationRepository
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val tokenManager: TokenManager,
    private val meetingRepository: MeetingRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState

    private var currentUserId: Int = -1
    private var currentFilters: FilterRequest? = null

    init {
        currentUserId = tokenManager.getUserId()
        if (currentUserId == -1) {
            _uiState.update { it.copy(errorMessage = "Korisnik nije prijavljen") }
        }
    }

    fun setLocation(latitude: Double, longitude: Double) {
        _uiState.update {
            it.copy(
                currentLatitude = latitude,
                currentLongitude = longitude
            )
        }
    }

    fun saveCurrentLocation() {
        val lat = _uiState.value.currentLatitude
        val lon = _uiState.value.currentLongitude

        if (lat != null && lon != null) {
            viewModelScope.launch {
                try {
                    userRepository.updateUserLocation(currentUserId, lat, lon)
                    Log.d("MapViewModel", "Lokacija sačuvana: $lat, $lon")
                } catch (e: Exception) {
                    Log.e("MapViewModel", "Greška pri čuvanju lokacije", e)
                }
            }
        }
    }

    fun setFilters(filters: FilterRequest?) {
        currentFilters = filters
    }

    fun loadNearbyUsers() {
        val lat = _uiState.value.currentLatitude
        val lon = _uiState.value.currentLongitude

        if (lat == null || lon == null) {
            _uiState.update {
                it.copy(errorMessage = "Lokacija nije dostupna")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val request = NearbyUsersRequest(
                    latitude = lat,
                    longitude = lon,
                    radiusKm = 2.0,
                    filters = currentFilters
                )

                val users = userRepository.getNearbyUsers(currentUserId, request)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        nearbyUsers = users
                    )
                }
            } catch (e: Exception) {
                Log.e("MapViewModel", "Greška pri učitavanju korisnika", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Greška pri učitavanju korisnika"
                    )
                }
            }
        }
    }

    fun toggleUserList() {
        _uiState.update {
            it.copy(showUserList = !it.showUserList)
        }
    }

    fun hideUserList() {
        _uiState.update {
            it.copy(showUserList = false)
        }
    }

    // Dodato: Učitavanje postojećih zahteva za sastanak
    fun loadPendingRequestsForMeeting(meetingId: Int) {
        viewModelScope.launch {
            try {
                val result = meetingRepository.getMeetingRequests(meetingId)
                result.onSuccess { requests ->
                    val pendingUserIds = requests.map { it.userId }.toSet()
                    _uiState.update { it.copy(pendingRequestUserIds = pendingUserIds) }
                    Log.d("MapViewModel", "Učitano ${pendingUserIds.size} pending zahteva")
                }.onFailure { error ->
                    Log.e("MapViewModel", "Greška pri učitavanju pending zahteva: ${error.message}")
                }
            } catch (e: Exception) {
                Log.e("MapViewModel", "Greška pri učitavanju pending zahteva", e)
            }
        }
    }

    fun sendInvites(meetingId: Int, userIds: List<Int>, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val currentUserId = tokenManager.getUserId()
                var sveNotifikacijePoslate = true

                val result = meetingRepository.inviteUsers(meetingId, userIds)

                if (result.isSuccess) {
                    userIds.forEach { selectedUserId ->
                        val invitation = MeetingInvitationDto(
                            senderId = currentUserId,
                            receiverId = selectedUserId,
                            meetingId = meetingId
                        )

                        val response = notificationRepository.inviteToMeeting(invitation)

                        if (response.isSuccess && response.getOrDefault(false)) {
                            Log.d("NOTIF_USPEH", "Notifikacija uspešno poslata korisniku: $selectedUserId")
                        } else {
                            sveNotifikacijePoslate = false
                            Log.e("NOTIF_GRESKA", "Greška pri slanju notifikacije za: $selectedUserId")
                        }
                    }

                    _uiState.update { it.copy(isLoading = false) }
                    onComplete(sveNotifikacijePoslate)
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                    onComplete(false)
                }

            } catch (e: Exception) {
                Log.e("MapViewModel", "Greška pri slanju invite-a", e)
                _uiState.update { it.copy(isLoading = false) }
                onComplete(false)
            }
        }
    }
}