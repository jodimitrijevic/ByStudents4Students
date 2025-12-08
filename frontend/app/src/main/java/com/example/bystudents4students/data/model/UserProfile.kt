package com.example.bystudents4students.data.model

import com.google.gson.annotations.SerializedName

data class UserProfile(
    val id: Int?,
    val firstName: String?,
    val lastName: String?,
    @SerializedName("profileImage")
    val imageUrl: String?,
    val facultyName: String?,
    val universityName: String?,
    val studyLevel: String?,
    val studyYear: Int?,
    val interestNames: List<String>?,
    val rating1: Int?,
    val rating2: Int?,
    val rating3: Int?
)