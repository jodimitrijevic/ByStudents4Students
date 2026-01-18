package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.MeetingApi
import com.example.bystudents4students.data.api.StudyProgramApi
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.di.RegularRetrofit
import javax.inject.Inject

class StudyProgramImpl @Inject constructor(
    @RegularRetrofit private val studyProgramApi : StudyProgramApi
) : StudyProgramRepository  {
    override suspend fun getStudyProgramsByFaculty(facultyId: Int): List<StudyProgram> {
        return studyProgramApi.getStudyProgramsByFaculty(facultyId)
    }
    override suspend fun getStudyLevelsByFaculty(facultyId: Int): List<String> {
        return studyProgramApi.getStudyLevelsByFaculty(facultyId)
    }
    override suspend fun getStudyProgramsByFacultyAndLevel(facultyId: Int, level: String): List<StudyProgram> {
        return studyProgramApi.getStudyProgramsByFacultyAndLevel(facultyId, level)
    }
    override suspend fun getAllStudyPrograms(): List<StudyProgram> {
        return studyProgramApi.getAllStudyPrograms()
    }

    override suspend fun getProgramDuration(programId: Int): Int {
        return try {
            studyProgramApi.getProgramDuration(programId)
        } catch (e: Exception) {
            throw Exception("Nije moguće dohvatiti trajanje za program ID: $programId. Proverite konekciju ili bazu.")
        }
    }

    override suspend fun getStudyProgramsByLevel(level: String): List<StudyProgram> {
        return studyProgramApi.getStudyProgramsByLevel(level)
    }
}