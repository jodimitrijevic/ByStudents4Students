package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.Faculty
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MeetingCreateRequest
import com.example.bystudents4students.data.model.MeetingParticipantDto
import com.example.bystudents4students.data.model.MeetingUpdateDto
import com.example.bystudents4students.data.model.MeetingUpdateResponse
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.Subject
import com.example.bystudents4students.data.model.University
import retrofit2.Response

interface MeetingRepository {
    suspend fun createMeeting(request: MeetingCreateRequest): Response<MeetingCreateRequest>
    suspend fun deleteMeeting(id: Int): Boolean
    suspend fun getInterests(): List<Interest>
    suspend fun getUniversities(): List<University>
    suspend fun getAllFaculties(): List<Faculty>
    suspend fun getFacultiesByUniversity(universityId: Int): List<Faculty>
    suspend fun getAllStudyPrograms(): List<StudyProgram>
    suspend fun getStudyProgramsByFaculty(facultyId: Int): List<StudyProgram>
    suspend fun getAllSubjects(): List<Subject>
    suspend fun getSubjectsByProgram(programId: Int): List<Subject>

    suspend fun getStudyLevelsByFaculty(facultyId: Int): List<String>

    suspend fun getStudyProgramsByFacultyAndLevel(facultyId: Int, level: String): List<StudyProgram>

    suspend fun getStudyYearsByProgram(programId: Int): List<Int>

    suspend fun getSubjectsByProgramAndYear(programId: Int, year: Int): List<Subject>

    suspend fun getMeetingById(id: Int): Result<MeetingUpdateResponse>

    suspend fun updateMeeting(id: Int, dto: MeetingUpdateDto): Result<Unit>

    suspend fun getInterestById(id: Int): Result<Interest>

    suspend fun getSubjectById(id: Int): Result<Subject>

    suspend fun getMeetingParticipants(meetingId: Int): Result<List<MeetingParticipantDto>>

    suspend fun removeParticipant(
        meetingId: Int,
        userId: Int
    ): Result<Unit>
}