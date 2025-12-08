package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.UserProfile
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {
    @GET("User/{id}")
    suspend fun getUserProfile(@Path("id") userId: Int): UserProfile
}