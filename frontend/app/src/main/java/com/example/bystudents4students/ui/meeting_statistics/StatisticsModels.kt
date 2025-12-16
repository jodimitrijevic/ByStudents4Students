package com.example.bystudents4students.ui.meeting_statistics

data class TypeStatistic(
    val typeName: String,
    val count: Int
)
data class SubjectStatistic(
    val subjectName: String?,
    val count: Int
)

data class MonthlyStatistic(
    val monthName: String,
    val groupCount: Int,
    val individualCount: Int
)

data class StatisticsUiState(
    val typeStats: List<TypeStatistic> = emptyList(),
    val monthlyStats: List<MonthlyStatistic> = emptyList(),
    val subjectStats: List<SubjectStatistic> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)