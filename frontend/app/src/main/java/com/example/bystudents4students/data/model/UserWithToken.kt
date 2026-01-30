package com.example.bystudents4students.data.model

import com.google.gson.annotations.SerializedName

data class UserWithToken(
    val id: Int,
    val firstName: String?,
    val lastName: String?,
    val email: String?,
    val facultyId: Int?,
    val universityId: Int?,
    val studyProgramId: Int?,
    val studyProgramName: String?,
    val facultyName: String?,
    val universityName: String?,
    val studyLevel: String?,
    val studyYear: Int?,
    val gender: String?,
    @SerializedName("profileImage")
    val imageUrl: String?,
    val reportCount: Int?,
    val rating1: Double?,
    val rating2: Double?,
    val rating3: Double?,
    val status: String?,
    val interestNames: List<String>?,
    val interestIds: List<Int>?,
    val accessToken: String?,
    val refreshToken: String?,
)
