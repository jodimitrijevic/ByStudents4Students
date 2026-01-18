package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.StudyProgram
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface StudyProgramApi {
    @GET("StudyProgram/faculty/{facultyId}")
    suspend fun getStudyProgramsByFaculty(@Path("facultyId") facultyId: Int): List<StudyProgram>

    @GET("StudyProgram")
    suspend fun getAllStudyPrograms(): List<StudyProgram>

    @GET("StudyProgram/faculty/{facultyId}/levels")
    suspend fun getStudyLevelsByFaculty(
        @Path("facultyId") facultyId: Int
    ): List<String>

    @GET("StudyProgram/faculty/{facultyId}/level/{level}")
    suspend fun getStudyProgramsByFacultyAndLevel(
        @Path("facultyId") facultyId: Int,
        @Path("level") level: String
    ): List<StudyProgram>

    @GET("StudyProgram/{id}/duration")
    suspend fun getProgramDuration(@Path("id") programId: Int): Int

    @GET("StudyProgram/by-level")
    suspend fun getStudyProgramsByLevel(
        @Query("level") level: String
    ): List<StudyProgram>
}