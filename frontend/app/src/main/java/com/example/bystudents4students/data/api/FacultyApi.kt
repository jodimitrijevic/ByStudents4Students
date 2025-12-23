package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.Faculty
import retrofit2.http.GET
import retrofit2.http.Path

interface FacultyApi {
    @GET("Faculty")
    suspend fun getAllFaculties(): List<Faculty>

    @GET("Faculty/university/{universityId}")
    suspend fun getFacultiesByUniversity(@Path("universityId") universityId: Int): List<Faculty>
}