package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.EmailRequest
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.PasswordRequest
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.UserCreateRequest
import com.example.bystudents4students.data.model.RegistrationResponse
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.Response
interface ApiService {
    @GET("StudyProgram/faculty/{facultyId}")
    suspend fun getStudyProgramsByFaculty(@Path("facultyId") facultyId: Int): List<StudyProgram>

    @GET("Interest")
    suspend fun getAllInterests(): List<Interest>

    @PUT("User/{id}")
    suspend fun updateUserProfile(@Path("id") userId: Int, @Body profile: UserCreateRequest)
    @GET("User/{id}")
    suspend fun getUserProfile(@Path("id") userId: Int): UserProfile

    @POST("Auth/register-email")
    suspend fun registerEmail(@Body request: EmailRequest): Response<String>

    @POST("Auth/register")
    suspend fun register(@Body request: PasswordRequest): Response<RegistrationResponse>

}