package com.example.bystudents4students.ui.filter_page

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import com.example.bystudents4students.data.model.FilterRequest

@HiltViewModel
class SharedFilterViewModel @Inject constructor() : ViewModel() {

    private val _filters = MutableStateFlow<FilterRequest?>(null)
    val filters: StateFlow<FilterRequest?> = _filters

    fun applyFilters(filters: FilterRequest) {
        _filters.value = filters
    }

    fun clearFilters() {
        _filters.value = null
    }
}
