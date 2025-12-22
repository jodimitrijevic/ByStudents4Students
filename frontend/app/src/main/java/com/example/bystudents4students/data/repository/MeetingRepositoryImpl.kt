package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.MeetingApi
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MeetingCreateRequest
import com.example.bystudents4students.data.model.MeetingHistory
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.di.RegularRetrofit
import retrofit2.Response
import javax.inject.Inject

class MeetingRepositoryImpl @Inject constructor(
    @RegularRetrofit private val apiService: MeetingApi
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
    override suspend fun getMeetingHistory(userId: Int): List<MeetingHistory> {
        return apiService.getMeetingHistory(userId)
    }
    override suspend fun getMeetingDetails(meetingId: Int): MeetingHistoryDetails {
        return apiService.getMeetingDetails(meetingId)
    }
    override suspend fun getActiveMeetings(userId: Int): List<MeetingHistoryDetails> {
        return apiService.getActiveMeetings(userId)
    }
}