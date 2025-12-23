package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.Subject

interface SubjectRepository {
    suspend fun getAllSubjects(): List<Subject>
    suspend fun getSubjectsByProgram(programId: Int): List<Subject>
    suspend fun getStudyYearsByProgram(programId: Int): List<Int>
    suspend fun getSubjectsByProgramAndYear(programId: Int, year: Int): List<Subject>
    suspend fun getSubjectById(id: Int): Result<Subject>
}