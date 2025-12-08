package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.UserProfile

interface UserRepository {
    suspend fun getUserProfile(userId: Int): UserProfile
}