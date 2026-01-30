package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.StudyProgramApi
import com.example.bystudents4students.data.api.SubjectApi
import com.example.bystudents4students.data.model.Subject
import com.example.bystudents4students.di.RegularRetrofit
import javax.inject.Inject

class SubjectRepositoryImpl @Inject constructor(
    @RegularRetrofit private val subjectApi: SubjectApi
) : SubjectRepository  {
    override suspend fun getAllSubjects(): List<Subject> {
        return subjectApi.getAllSubjects()
    }
    override suspend fun getSubjectsByProgram(programId: Int): List<Subject> {
        return subjectApi.getSubjectsByProgram(programId)
    }
    override suspend fun getStudyYearsByProgram(programId: Int): List<Int> {
        return subjectApi.getStudyYearsByProgram(programId)
    }
    override suspend fun getSubjectsByProgramAndYear(programId: Int, year: Int): List<Subject> {
        return subjectApi.getSubjectsByProgramAndYear(programId, year)
    }
    override suspend fun getSubjectById(id: Int): Result<Subject> =
        runCatching { subjectApi.getSubjectById(id) }
}