package com.example.bystudents4students.data.model

data class RegistrationResponse(
    val id: Int,
    val email: String,
    val facultyId: Int,
    val universityId: Int,
//    val accessToken: String,
//    val refreshToken: String
)