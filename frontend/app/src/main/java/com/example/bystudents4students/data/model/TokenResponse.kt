package com.example.bystudents4students.data.model

data class TokenResponse (
    val accessToken: String?,
    val refreshToken: String?,
    val userId :  Int?,
    val status : String
)