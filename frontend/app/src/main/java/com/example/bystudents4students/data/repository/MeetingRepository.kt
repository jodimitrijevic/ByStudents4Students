package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MeetingCreateRequest
import com.example.bystudents4students.data.model.MeetingHistory
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import retrofit2.Response

interface MeetingRepository {
    suspend fun createMeeting(request: MeetingCreateRequest): Response<MeetingCreateRequest>
    suspend fun deleteMeeting(id: Int): Boolean
    suspend fun getInterests(): List<Interest>
    suspend fun getMeetingHistory(userId: Int): List<MeetingHistory>
    suspend fun getMeetingDetails(meetingId: Int): MeetingHistoryDetails
    suspend fun getActiveMeetings(userId: Int): List<MeetingHistoryDetails>
}