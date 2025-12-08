package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.ApiService
import com.example.bystudents4students.data.model.UserProfile
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : UserRepository {
    override suspend fun getUserProfile(userId: Int): UserProfile {
        return apiService.getUserProfile(userId)
    }
}