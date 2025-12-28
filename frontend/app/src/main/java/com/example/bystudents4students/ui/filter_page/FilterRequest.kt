package com.example.bystudents4students.data.model

data class FilterRequest(
    val cityId: Int? = null,
    val universityId: Int? = null,
    val facultyId: Int? = null,
    val studyProgramId: Int? = null,
    val studyLevel: String? = null,
    val studyYear: Int? = null,
    val gender: String? = null,
    val activityTypeInterestIds: List<Int>? = null,
    val subjectId: Int? = null
)
