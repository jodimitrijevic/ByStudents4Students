package com.example.bystudents4students.data.repository

import android.util.Log
import com.example.bystudents4students.data.api.MeetingApi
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

    override suspend fun getMeetingById(id: Int): Result<MeetingUpdateResponse> =
        runCatching { apiService.getMeetingById(id) }

    override suspend fun updateMeeting(id: Int, dto: MeetingUpdateDto): Result<Unit> {
        return try {
            Log.d("MeetingRepository", "Poziv updateMeeting za id=$id sa dto=$dto")
            val response = apiService.updateMeeting(id, dto)
            Log.d("MeetingRepository", "Response: ${response.code()} - ${response.message()}")
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Log.e("MeetingRepository", "Greška pri updateMeeting", e)
            Result.failure(e)
        }
    }

    override suspend fun getInterestById(id: Int): Result<Interest> =
        runCatching { apiService.getInterestById(id) }

    override suspend fun getSubjectById(id: Int): Result<Subject> =
        runCatching { apiService.getSubjectById(id) }

    override suspend fun getMeetingParticipants(meetingId: Int): Result<List<MeetingParticipantDto>> {
        return try {
            Result.success(apiService.getMeetingParticipants(meetingId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeParticipant(meetingId: Int, userId: Int): Result<Unit> {
        return try {
            val response = apiService.removeParticipant(meetingId, userId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Neuspelo brisanje učesnika. Pokušajte ponovo kasnije."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Greška u komunikaciji sa serverom. Proverite konekciju."))
        }
    }
}