package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MeetingCreateRequest
import retrofit2.Response

interface MeetingRepository {
    suspend fun createMeeting(request: MeetingCreateRequest): Response<MeetingCreateRequest>
    suspend fun deleteMeeting(id: Int): Boolean
    suspend fun getInterests(): List<Interest>
}