package com.example.bystudents4students.data.model

data class UserSearchRequest(
    val currentUserId: Int,
    val query: String,
    val filters: FilterRequest? = null
)
