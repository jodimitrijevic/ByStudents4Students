package com.example.bystudents4students.data.api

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
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface MeetingApi {
    @POST("meeting")
    suspend fun createMeeting(
        @Body meetingCreateRequest: MeetingCreateRequest
    ): Response<MeetingCreateRequest>

    @DELETE("Meeting/{id}")
    suspend fun deleteMeeting(@Path("id") id: Int)

    @GET("Interest")
    suspend fun getAllInterests(): List<Interest>

    @GET("University")
    suspend fun getUniversities(): List<University>

    @GET("Faculty")
    suspend fun getAllFaculties(): List<Faculty>

    @GET("Faculty/university/{universityId}")
    suspend fun getFacultiesByUniversity(@Path("universityId") universityId: Int): List<Faculty>

    @GET("StudyProgram")
    suspend fun getAllStudyPrograms(): List<StudyProgram>

    @GET("StudyProgram/faculty/{facultyId}")
    suspend fun getStudyProgramsByFaculty(@Path("facultyId") facultyId: Int): List<StudyProgram>

    @GET("Subject")
    suspend fun getAllSubjects(): List<Subject>

    @GET("Subject/study-program/{programId}")
    suspend fun getSubjectsByProgram(@Path("programId") programId: Int): List<Subject>

    @GET("StudyProgram/faculty/{facultyId}/levels")
    suspend fun getStudyLevelsByFaculty(
        @Path("facultyId") facultyId: Int
    ): List<String>

    @GET("StudyProgram/faculty/{facultyId}/level/{level}")
    suspend fun getStudyProgramsByFacultyAndLevel(
        @Path("facultyId") facultyId: Int,
        @Path("level") level: String
    ): List<StudyProgram>

    @GET("Subject/study-programs/{programId}/years")
    suspend fun getStudyYearsByProgram(
        @Path("programId") programId: Int
    ): List<Int>

    @GET("Subject/study-programs/{programId}/subjects")
    suspend fun getSubjectsByProgramAndYear(
        @Path("programId") programId: Int,
        @Query("year") year: Int
    ): List<Subject>

    @GET("Meeting/update/{id}")
    suspend fun getMeetingById(
        @Path("id") id: Int
    ): MeetingUpdateResponse

    @PUT("Meeting/{id}")
    suspend fun updateMeeting(
        @Path("id") id: Int,
        @Body dto: MeetingUpdateDto
    ): Response<Unit>

    @GET("Interest/{id}")
    suspend fun getInterestById(@Path("id") id: Int): Interest

    @GET("Subject/{id}")
    suspend fun getSubjectById(@Path("id") id: Int): Subject

    @GET("Meeting/{meetingId}/participants")
    suspend fun getMeetingParticipants(
        @Path("meetingId") meetingId: Int
    ): List<MeetingParticipantDto>

    @DELETE("Meeting/{meetingId}/participants/{userId}")
    suspend fun removeParticipant(
        @Path("meetingId") meetingId: Int,
        @Path("userId") userId: Int
    ): Response<Unit>
}