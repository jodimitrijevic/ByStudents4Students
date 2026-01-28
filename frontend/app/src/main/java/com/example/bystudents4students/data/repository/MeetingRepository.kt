package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.InviteRequest
import com.example.bystudents4students.data.model.MeetingCreateRequest
import com.example.bystudents4students.data.model.MeetingParticipantDto
import com.example.bystudents4students.data.model.MeetingUpdateDto
import com.example.bystudents4students.data.model.MeetingUpdateResponse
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
    suspend fun getMeetingHistoryDetails(meetingId: Int): MeetingHistoryDetails
    suspend fun getMeetingDetails(meetingId: Int): MeetingViewDto
    suspend fun getMeetingDetails2(meetingId: Int): MeetingHistoryDetails
    suspend fun getActiveMeetings(userId: Int): List<MeetingViewDto>
    suspend fun getMeetingRequests(meetingId: Int): Result<List<MeetingParticipantDto>>
    suspend fun removeRequest( meetingId: Int, userId: Int): Result<Unit>
    suspend fun getRecommendedMeetings(userId: Int): List<RecommendedMeetingDto>
    suspend fun getFilteredRecommendedMeetings(userId: Int, filters: RecommendedMeetingFilter): List<RecommendedMeetingDto>
    suspend fun isUserMember(meetingId: Int): Result<Boolean>
    suspend fun joinPublicMeeting(meetingId: Int): Result<Unit>
    suspend fun joinPrivateMeeting(meetingId: Int): Result<Unit>
    suspend fun inviteUsers(meetingId: Int, userIds: List<Int>): Result<Unit>
}