package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.StudyProgram
import retrofit2.http.GET
import retrofit2.http.Path

interface StudyProgramApi {
    @GET("StudyProgram/faculty/{facultyId}")
    suspend fun getStudyProgramsByFaculty(@Path("facultyId") facultyId: Int): List<StudyProgram>
}