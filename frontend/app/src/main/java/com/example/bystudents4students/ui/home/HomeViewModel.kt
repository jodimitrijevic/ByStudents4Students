package com.example.bystudents4students.ui.home

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import com.example.bystudents4students.data.model.UserProfile
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.data.model.FilterRequest
import com.example.bystudents4students.data.model.RecommendedMeetingFilter
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val meetingRepository: MeetingRepository,
    private val savedStateHandle: SavedStateHandle,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    private val _filters = MutableStateFlow<FilterRequest?>(null)
    val filters: StateFlow<FilterRequest?> = _filters

    private val _meetingFilters = MutableStateFlow<RecommendedMeetingFilter?>(null)
    val meetingFiltersFlow: StateFlow<RecommendedMeetingFilter?> = _meetingFilters

    private val _searchQuery = MutableStateFlow(
        savedStateHandle.get<String>("search_query") ?: ""
    )
    val searchQuery: StateFlow<String> = _searchQuery

    private var currentUserId: Int = -1

    init {
        initializeUserId()
        if(currentUserId != -1)
        {
            loadCurrentUser()
        }
        else{
            _uiState.update { it.copy(errorMessage = "Korisnik nije prijavljen") }
        }
    }

    fun setFilters(filters: FilterRequest?) {
        _filters.value = filters
    }

    fun setMeetingFilters(filters: RecommendedMeetingFilter?) {
        _meetingFilters.value = filters
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        savedStateHandle["search_query"] = query

        if (query.isNotEmpty()) {
            searchUsers(query)
        } else {
            val currentFilters = _filters.value
            if (currentFilters != null) {
                loadFilteredRecommendedUsers(currentFilters)
            } else {
                loadRecommendedUsers()
            }
        }
    }

    fun clearSearch() {
        _searchQuery.value = ""
        savedStateHandle["search_query"] = ""

        val currentFilters = _filters.value
        if (currentFilters != null) {
            loadFilteredRecommendedUsers(currentFilters)
        } else {
            loadRecommendedUsers()
        }
    }

    private fun searchUsers(query: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingUsers = true, recommendedUsers = emptyList(), errorMessage = null) }

            try {
                val currentFilters = _filters.value
                val users = userRepository.searchUsersByName(currentUserId, query, currentFilters)
                _uiState.update {
                    it.copy(
                        isLoadingUsers = false,
                        recommendedUsers = users,
                        errorMessage = if (users.isEmpty()) "Nema korisnika sa tim imenom." else null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingUsers = false,
                        recommendedUsers = emptyList(),
                        errorMessage = e.message ?: "Greška pri pretrazi korisnika"
                    )
                }
            }
        }
    }

    private fun initializeUserId() {
        val savedUserId = tokenManager.getUserId()
        Log.d("HomeViewModel", "ID uspešno postavljen: $savedUserId")
//        if (savedUserId != -1) {
//            this.currentUserId = savedUserId
//        }
        if (savedUserId == -1) {
            viewModelScope.coroutineContext.cancelChildren()
            return
        }
        this.currentUserId = savedUserId
    }

    fun loadCurrentUser() {
        viewModelScope.launch {
            try {
                val user: UserProfile = userRepository.getUserProfile(currentUserId)
                _uiState.update { it.copy(currentUser = user) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Greška pri učitavanju korisnika") }
            }
        }
    }

    fun loadRecommendedUsers() {
        if (tokenManager.getAccessToken() == null) {
            Log.d("AUTH_DEBUG", "Preskačem učitavanje preporuka jer nema tokena.")
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingUsers = true, recommendedUsers = emptyList(), errorMessage = null)
            }

            try {
                val users = userRepository.getRecommendedUsers(currentUserId)

                _uiState.update {
                    it.copy(
                        isLoadingUsers = false,
                        recommendedUsers = users,
                        errorMessage = if (users.isEmpty()) "Nema preporučenih korisnika trenutno." else null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingUsers = false,
                        recommendedUsers = emptyList(),
                        errorMessage = e.message
                            ?: "Greška pri učitavanju preporučenih korisnika"
                    )
                }
            }
        }
    }

    fun loadRecommendedMeetings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMeetings = true, recommendedMeetings = emptyList(), errorMessage = null) }
            try {
                Log.d("HomeViewModel", "Slanje filtera: $filters")
                val meetings = meetingRepository.getRecommendedMeetings(currentUserId)
                _uiState.update {
                    it.copy(
                        isLoadingMeetings = false,
                        recommendedMeetings = meetings,
                        errorMessage = if (meetings.isEmpty()) "Nema preporučenih sastanaka." else null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoadingMeetings = false, recommendedMeetings = emptyList(), errorMessage = e.message ?: "Greška pri učitavanju sastanaka")
                }
            }
        }
    }

    fun setActiveTab(tab: HomeTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun loadFilteredRecommendedUsers(
        filters: FilterRequest
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(recommendedUsers = emptyList(), isLoadingUsers = true, errorMessage = null)
            }

            try {
                val users =
                    userRepository.getFilteredRecommendedUsers(currentUserId, filters)

                _uiState.update {
                    it.copy(
                        isLoadingUsers = false,
                        recommendedUsers = users,
                        errorMessage = if (users.isEmpty()) "Nema preporučenih korisnika za izabrane filtere." else null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingUsers = false,
                        recommendedUsers = emptyList(),
                        errorMessage = e.message ?: "Greška pri filtriranju"
                    )
                }
            }
        }
    }

    fun loadFilteredRecommendedMeetings(filters: RecommendedMeetingFilter) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMeetings = true, recommendedMeetings = emptyList(), errorMessage = null) }

            try {
                val meetings = meetingRepository.getFilteredRecommendedMeetings(currentUserId, filters)
                _uiState.update {
                    it.copy(
                        isLoadingMeetings = false,
                        recommendedMeetings = meetings,
                        errorMessage = if (meetings.isEmpty()) "Nema sastanaka za izabrane filtere." else null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingMeetings = false,
                        recommendedMeetings = emptyList(),
                        errorMessage = e.message ?: "Greška pri filtriranju sastanaka"
                    )
                }
            }
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            loadCurrentUser()

            val currentSearchQuery = _searchQuery.value

            if (currentSearchQuery.isNotEmpty()) {
                searchUsers(currentSearchQuery)
            } else {
                val currentFilters = _filters.value
                if (currentFilters != null) {
                    loadFilteredRecommendedUsers(currentFilters)
                } else {
                    loadRecommendedUsers()
                }
            }

            val currentMeetingFilters = _meetingFilters.value
            if (currentMeetingFilters != null) {
                loadFilteredRecommendedMeetings(currentMeetingFilters)
            } else {
                loadRecommendedMeetings()
            }
        }
    }
}