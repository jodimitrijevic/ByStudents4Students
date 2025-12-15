package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.MeetingApi
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MeetingCreateRequest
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
}