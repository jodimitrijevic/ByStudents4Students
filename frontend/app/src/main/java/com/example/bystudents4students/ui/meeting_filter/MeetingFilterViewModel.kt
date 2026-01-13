package com.example.bystudents4students.ui.meeting_filter

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import com.example.bystudents4students.data.model.RecommendedMeetingFilter
import com.example.bystudents4students.data.model.Subject

@HiltViewModel
class MeetingFilterViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(MeetingFilterUiState())
    val uiState: StateFlow<MeetingFilterUiState> = _uiState

    fun setType(value: String?) =
        _uiState.update { it.copy(type = value) }

    fun setSubject(value: String?) =
        _uiState.update { it.copy(subject = value) }

    fun setLocation(value: String?) =
        _uiState.update { it.copy(location = value) }

    fun setDateFrom(value: String?) =
        _uiState.update { it.copy(dateFrom = value) }

    fun setDateTo(value: String?) =
        _uiState.update { it.copy(dateTo = value) }

    fun setMinParticipants(value: Int?) =
        _uiState.update { it.copy(minParticipants = value) }

    fun setMaxParticipants(value: Int?) =
        _uiState.update { it.copy(maxParticipants = value) }

    fun buildFilter(): RecommendedMeetingFilter {
        val state = _uiState.value
        return RecommendedMeetingFilter(
            type = state.type,
            subject = state.subject,
            location = state.location,
            dateFrom = state.dateFrom,
            dateTo = state.dateTo,
            minParticipants = state.minParticipants,
            maxParticipants = state.maxParticipants
        )
    }
}
