package com.example.bystudents4students.data.model

import com.google.gson.annotations.SerializedName

data class BlockedUserDto(
    val id: Int,
    val firstName: String?,
    val lastName: String?,
    val facultyName: String?,
    val universityName: String?,
    val profileImage: String?,
    val status: String?
)