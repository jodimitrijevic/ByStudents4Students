package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.StudyProgram
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path

interface ApiService {
    @GET("StudyProgram/faculty/{facultyId}")
    suspend fun getStudyProgramsByFaculty(@Path("facultyId") facultyId: Int): List<StudyProgram>

    @GET("Interest")
    suspend fun getAllInterests(): List<Interest>

    @Multipart
    @PUT("User/{id}")
    suspend fun updateUserProfile(
        @Path("id") userId: Int,
        @PartMap data: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part profileImage: MultipartBody.Part?
    ): Response<Unit>

    @GET("User/{id}")
    suspend fun getUserProfile(@Path("id") userId: Int): UserProfile
}