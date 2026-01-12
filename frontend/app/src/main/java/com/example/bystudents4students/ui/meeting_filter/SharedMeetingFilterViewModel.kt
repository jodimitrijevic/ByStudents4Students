package com.example.bystudents4students.ui.meeting_filter

import androidx.lifecycle.ViewModel
import com.example.bystudents4students.data.model.RecommendedMeetingFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SharedMeetingFilterViewModel : ViewModel() {
    private val _filters = MutableStateFlow<RecommendedMeetingFilter?>(null)
    val filters: StateFlow<RecommendedMeetingFilter?> = _filters

    fun applyFilters(filters: RecommendedMeetingFilter) {
        _filters.value = filters.copy()
    }

    fun clearFilters() {
        _filters.value = null
    }
}
