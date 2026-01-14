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
import com.example.bystudents4students.data.model.MeetingHistory
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.data.model.MeetingViewDto
import com.example.bystudents4students.data.model.RecommendedMeetingDto
import com.example.bystudents4students.data.model.RecommendedMeetingFilter
import retrofit2.Response

interface MeetingRepository {
    suspend fun createMeeting(request: MeetingCreateRequest): Response<Int>
    suspend fun deleteMeeting(id: Int): Boolean
    suspend fun getMeetingById(id: Int): Result<MeetingUpdateResponse>
    suspend fun updateMeeting(id: Int, dto: MeetingUpdateDto): Result<Unit>
    suspend fun getMeetingParticipants(meetingId: Int): Result<List<MeetingParticipantDto>>
    suspend fun removeParticipant( meetingId: Int, userId: Int): Result<Unit>
    suspend fun getMeetingHistory(userId: Int): List<MeetingHistory>
    suspend fun getMeetingDetails(meetingId: Int): MeetingViewDto
    suspend fun getMeetingDetails2(meetingId: Int): MeetingHistoryDetails
    suspend fun getActiveMeetings(userId: Int): List<MeetingViewDto>
    suspend fun getMeetingRequests(meetingId: Int): Result<List<MeetingParticipantDto>>
    suspend fun removeRequest( meetingId: Int, userId: Int): Result<Unit>
    suspend fun getRecommendedMeetings(userId: Int): List<RecommendedMeetingDto>
    suspend fun getFilteredRecommendedMeetings(userId: Int, filters: RecommendedMeetingFilter): List<RecommendedMeetingDto>
    suspend fun isUserMember(meetingId: Int): Result<Boolean>
    suspend fun joinPublicMeeting(meetingId: Int): Result<Unit>
}