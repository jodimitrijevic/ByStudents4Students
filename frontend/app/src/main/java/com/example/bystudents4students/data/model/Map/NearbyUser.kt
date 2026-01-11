package com.example.bystudents4students.data.model.Map

data class NearbyUser(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val profileImage: String?,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double,
    val matchScore: Int,
    val facultyName: String?,
    val studyProgramName: String?
)