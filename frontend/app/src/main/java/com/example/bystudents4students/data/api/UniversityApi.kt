package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.University
import retrofit2.http.GET

interface UniversityApi {
    @GET("University")
    suspend fun getUniversities(): List<University>
}