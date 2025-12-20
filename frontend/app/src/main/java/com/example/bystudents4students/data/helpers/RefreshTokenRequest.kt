package com.example.bystudents4students.data.helpers

data class RefreshTokenRequest (
    val userId: Int,
    val refreshToken: String
)