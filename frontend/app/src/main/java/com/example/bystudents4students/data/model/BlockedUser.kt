package com.example.bystudents4students.data.model

import com.google.gson.annotations.SerializedName

data class BlockedUser(
    val id: Int,
    val firstName: String,
    val lastName: String,
    @SerializedName("profileImage")
    val imageUrl: String?
)