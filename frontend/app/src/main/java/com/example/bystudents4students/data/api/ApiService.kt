package com.example.bystudents4students.data.api
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.UserCreateRequest
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Body
import retrofit2.http.Path

interface ApiService {
    @GET("api/study-program/by-faculty/{facultyId}")
    suspend fun getStudyProgramsByFaculty(@Path("facultyId") facultyId: Int): List<StudyProgram>

    @GET("api/interest")
    suspend fun getAllInterests(): List<Interest>

    @PUT("api/user/{id}")
    suspend fun updateUserProfile(@Path("id") userId: Int, @Body profile: UserCreateRequest)
}