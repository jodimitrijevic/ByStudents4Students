package com.example.bystudents4students.data.model

data class UserCreateRequest (
    val firstName: String,
    val lastName: String,
    val studyProgramId: Int?,
    val studyYear: Int,
    val studyLevel: String,
    val gender: String?,
    val interestIds: List<Int>,
    val status: String
)