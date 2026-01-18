package com.example.bystudents4students.data.model

data class RecommendedUser(
    val userId: Int,
    val firstName: String,
    val lastName: String,
    val profileImage: String?,
    val facultyName: String,
    val studyProgramName: String,
    val cityName: String?,
    val matchScore: Double,
    val status: String?,
    val latitude: Double? = null,
    val longitude: Double? = null
)