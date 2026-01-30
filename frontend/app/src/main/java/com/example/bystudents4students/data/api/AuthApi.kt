package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.helpers.RefreshTokenRequest
import com.example.bystudents4students.data.model.EmailRequest
import com.example.bystudents4students.data.model.MessageResponse
import com.example.bystudents4students.data.model.PasswordRequest
import com.example.bystudents4students.data.model.RegistrationResponse
import com.example.bystudents4students.data.model.TokenResponse
import com.example.bystudents4students.data.model.UserStatusResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface AuthApi {
    @POST("Auth/register-email")
    suspend fun registerEmail(@Body request: EmailRequest): Response<MessageResponse>

    @GET("Auth/check")
    suspend fun checkEmail(@Query ("email") email: String): Response<MessageResponse>

    @POST("Auth/register")
    suspend fun register(@Body request: PasswordRequest): Response<RegistrationResponse>

    @POST("Auth/login")
    suspend fun login(@Body request:PasswordRequest ) : Response<TokenResponse>

    @POST("Auth/refresh-token")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): TokenResponse

    @POST("Auth/refresh-token")
    fun refreshTokenSync(@Body request: RefreshTokenRequest): Call<TokenResponse>

    @POST("Auth/logout/{userId}")
    suspend fun logout(
        @Header("Authorization") token: String,
        @Path("userId") userId: Int
    ): Response<MessageResponse>

    @GET("Auth/check-with-status")
    suspend fun checkEmailWithStatus(@Query("email") email: String): Response<UserStatusResponse>
}