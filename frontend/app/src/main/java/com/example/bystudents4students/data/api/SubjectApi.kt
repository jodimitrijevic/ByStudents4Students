package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.Subject
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SubjectApi {
    @GET("Subject")
    suspend fun getAllSubjects(): List<Subject>

    @GET("Subject/study-program/{programId}")
    suspend fun getSubjectsByProgram(@Path("programId") programId: Int): List<Subject>

    @GET("Subject/study-programs/{programId}/years")
    suspend fun getStudyYearsByProgram(
        @Path("programId") programId: Int
    ): List<Int>

    @GET("Subject/study-programs/{programId}/subjects")
    suspend fun getSubjectsByProgramAndYear(
        @Path("programId") programId: Int,
        @Query("year") year: Int
    ): List<Subject>

    @GET("Subject/{id}")
    suspend fun getSubjectById(@Path("id") id: Int): Subject
}