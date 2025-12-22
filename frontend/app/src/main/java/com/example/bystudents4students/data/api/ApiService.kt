package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.EmailRequest
import com.example.bystudents4students.data.model.MessageResponse
import com.example.bystudents4students.data.model.PasswordRequest
import com.example.bystudents4students.data.model.BlockedUser
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MeetingHistory
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.RecommendedUser
import com.example.bystudents4students.data.model.City
import com.example.bystudents4students.data.model.University
import com.example.bystudents4students.data.model.Faculty
import com.example.bystudents4students.data.model.Subject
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
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.Path
import retrofit2.http.Query
import com.example.bystudents4students.data.model.FilterRequest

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
    @GET("BlockedUser/list/{userId}")
    suspend fun getBlockedUsers(@Path("userId") userId: Int): List<BlockedUser>

    @DELETE("BlockedUser/unblock/{blockerId}/{blockedId}")
    suspend fun unblockUser(
        @Path("blockerId") blockerId: Int,
        @Path("blockedId") blockedId: Int
    ): Response<Unit>

    @GET("Meeting/history/{userId}")
    suspend fun getMeetingHistory(@Path("userId") userId: Int): List<MeetingHistory>
    @GET("Meeting/active/{userId}")
    suspend fun getActiveMeetings(@Path("userId") userId: Int): List<MeetingHistoryDetails>
    @GET("Meeting/{id}")
    suspend fun getMeetingDetails(@Path("id") meetingId: Int): MeetingHistoryDetails

    @GET("User/{userId}/recommended")
    suspend fun getRecommendedUsers(
        @Path("userId") userId: Int
    ): List<RecommendedUser>
 
    @GET("City")
    suspend fun getCities(): List<City>

    @GET("University/by-city/{cityId}")
    suspend fun getUniversitiesByCity(
        @Path("cityId") cityId: Int
    ): List<University>

    @GET("Faculty/by-university/{universityId}")
    suspend fun getFacultiesByUniversity(
        @Path("universityId") universityId: Int
    ): List<Faculty>

    @GET("Subject/by-study-program/{studyProgramId}")
    suspend fun getSubjectsByStudyProgram(
        @Path("studyProgramId") studyProgramId: Int
    ): List<Subject>

    @GET("Interest/category/2")
    suspend fun getActivityTypes(): List<Interest>
    
    @POST("User/{userId}/recommended/filter")
    suspend fun getFilteredRecommendedUsers(
        @Path("userId") userId: Int,
        @Body filter: FilterRequest
    ): List<RecommendedUser>

}