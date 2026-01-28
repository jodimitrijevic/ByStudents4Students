package com.example.bystudents4students.data.model

data class UserStatusResponse(
    val status: String,
    val userId: Int?,
    val facultyId: Int?,
    val universityId: Int?
)
