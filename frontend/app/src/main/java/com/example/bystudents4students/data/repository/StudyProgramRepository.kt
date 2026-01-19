package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.StudyProgram
import retrofit2.http.Path

interface StudyProgramRepository {
    suspend fun getStudyProgramsByFaculty(facultyId: Int): List<StudyProgram>
    suspend fun getStudyLevelsByFaculty(facultyId: Int): List<String>
    suspend fun getStudyProgramsByFacultyAndLevel(facultyId: Int, level: String): List<StudyProgram>
    suspend fun getAllStudyPrograms(): List<StudyProgram>
    suspend fun getProgramDuration(@Path("id") programId: Int): Int
    suspend fun getStudyProgramsByLevel(level: String): List<StudyProgram>
}