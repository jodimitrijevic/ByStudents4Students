package com.example.bystudents4students.ui.map
import com.example.bystudents4students.data.model.Map.NearbyUser


data class MapUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val nearbyUsers: List<NearbyUser> = emptyList(),
    val currentLatitude: Double? = null,
    val currentLongitude: Double? = null,
    val showUserList: Boolean = false,
    val pendingRequestUserIds: Set<Int> = emptySet()
)