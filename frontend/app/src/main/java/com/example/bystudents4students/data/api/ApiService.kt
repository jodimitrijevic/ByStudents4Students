package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.EmailRequest
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MessageResponse
import com.example.bystudents4students.data.model.PasswordRequest
import com.example.bystudents4students.data.model.StudyProgram
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.PartMap
import com.example.bystudents4students.data.model.UserCreateRequest
import com.example.bystudents4students.data.model.RegistrationResponse
import com.example.bystudents4students.data.model.TokenResponse
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.Response
import retrofit2.http.Query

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

    @POST("Auth/register-email")
    suspend fun registerEmail(@Body request: EmailRequest): Response<MessageResponse>

    @GET("Auth/check")
    suspend fun checkEmail(@Query ("email") email: String): Response<MessageResponse>

    @POST("Auth/register")
    suspend fun register(@Body request: PasswordRequest): Response<RegistrationResponse>

    @POST("Auth/login")
    suspend fun login(@Body request:PasswordRequest ) : Response<TokenResponse>
}