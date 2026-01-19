package com.example.bystudents4students.ui.map

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.data.model.FilterRequest
import com.example.bystudents4students.data.model.Map.NearbyUser
import com.example.bystudents4students.data.model.Map.NearbyUsersRequest
import com.example.bystudents4students.data.repository.MeetingRepository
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
    private val meetingRepository: MeetingRepository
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

    fun loadRecommendedUsersForInvite(
        activityTypeId: Int,
        gender: String,
        interestId: Int,
        meetingId: Int
    ) {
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
                // Učitaj preporučene korisnike koristeći isti API kao RecommendUsersScreen
                val recommendedUsers = userRepository.getRankedPartners(
                    currentUserId = currentUserId,
                    activityTypeId = activityTypeId,
                    interestId = if (interestId > 0) interestId else null,
                    gender = gender,
                    meetingId = meetingId
                )

                // Konvertuj RecommendedUser u NearbyUser sa pravim koordinatama
                // VAŽNO: Filtriraj samo korisnike u krugu od 2km
                val nearbyUsers = recommendedUsers.mapNotNull { user ->
                    // Filtriraj korisnike koji nemaju lokaciju
                    if (user.latitude != null && user.longitude != null) {
                        // Izračunaj distancu od trenutne lokacije
                        val distance = calculateDistance(
                            lat, lon,
                            user.latitude, user.longitude
                        )

                        // SAMO korisnici u krugu od 2km
                        if (distance <= 2.0) {
                            NearbyUser(
                                id = user.userId,
                                firstName = user.firstName,
                                lastName = user.lastName,
                                profileImage = user.profileImage,
                                latitude = user.latitude,
                                longitude = user.longitude,
                                distanceKm = distance,
                                matchScore = user.matchScore.toInt(),
                                facultyName = user.facultyName,
                                studyProgramName = user.studyProgramName
                            )
                        } else {
                            null
                        }
                    } else null
                }

                _uiState.update {
                    it.copy(
                        nearbyUsers = nearbyUsers,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                Log.e("MapViewModel", "Greška pri učitavanju preporučenih korisnika", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Greška pri učitavanju korisnika"
                    )
                }
            }
        }
    }

    // Helper funkcija za računanje distance
    private fun calculateDistance(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val r = 6371.0 // Radius Zemlje u km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return Math.round(r * c * 10.0) / 10.0 // Zaokruži na 1 decimalu
    }

    // Slanje invite-a za više korisnika odjednom
    fun sendInvites(meetingId: Int, userIds: List<Int>, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val result = meetingRepository.inviteUsers(meetingId, userIds)
                _uiState.update { it.copy(isLoading = false) }
                onComplete(result.isSuccess)
            } catch (e: Exception) {
                Log.e("MapViewModel", "Greška pri slanju invite-a", e)
                _uiState.update { it.copy(isLoading = false) }
                onComplete(false)
            }
        }
    }
}