package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.MeetingApi
import com.example.bystudents4students.data.model.Faculty
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MeetingCreateRequest
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.Subject
import com.example.bystudents4students.data.model.University
import retrofit2.Response
import javax.inject.Inject

class MeetingRepositoryImpl @Inject constructor(
    private val apiService: MeetingApi
) : MeetingRepository {

    override suspend fun createMeeting(request: MeetingCreateRequest): Response<MeetingCreateRequest> {
        return apiService.createMeeting(request)
    }

    override suspend fun deleteMeeting(id: Int): Boolean {
        apiService.deleteMeeting(id)
        return true
    }

    override suspend fun getInterests(): List<Interest> {
        return apiService.getAllInterests()
    }

    override suspend fun getUniversities(): List<University> {
        return apiService.getUniversities()
    }

    override suspend fun getAllFaculties(): List<Faculty> {
        return apiService.getAllFaculties()
    }

    override suspend fun getFacultiesByUniversity(universityId: Int): List<Faculty> {
        return apiService.getFacultiesByUniversity(universityId)
    }

    override suspend fun getAllStudyPrograms(): List<StudyProgram> {
        return apiService.getAllStudyPrograms()
    }

    override suspend fun getStudyProgramsByFaculty(facultyId: Int): List<StudyProgram> {
        return apiService.getStudyProgramsByFaculty(facultyId)
    }

    override suspend fun getAllSubjects(): List<Subject> {
        return apiService.getAllSubjects()
    }

    override suspend fun getSubjectsByProgram(programId: Int): List<Subject> {
        return apiService.getSubjectsByProgram(programId)
    }

    override suspend fun getStudyLevelsByFaculty(facultyId: Int): List<String> {
        return apiService.getStudyLevelsByFaculty(facultyId)
    }

    override suspend fun getStudyProgramsByFacultyAndLevel(facultyId: Int, level: String): List<StudyProgram> {
        return apiService.getStudyProgramsByFacultyAndLevel(facultyId, level)
    }

    override suspend fun getStudyYearsByProgram(programId: Int): List<Int> {
        return apiService.getStudyYearsByProgram(programId)
    }

    override suspend fun getSubjectsByProgramAndYear(programId: Int, year: Int): List<Subject> {
        return apiService.getSubjectsByProgramAndYear(programId, year)
    }
}