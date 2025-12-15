package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.ApiService
import com.example.bystudents4students.data.model.BlockedUser
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MeetingHistory
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.UserCreateRequest
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : UserRepository {
    override suspend fun getUserProfile(userId: Int): UserProfile {
        return apiService.getUserProfile(userId)
    }
    override suspend fun getStudyProgramsByFaculty(facultyId: Int): List<StudyProgram> {
        return apiService.getStudyProgramsByFaculty(facultyId)
    }

    override suspend fun getAllInterests(): List<Interest> {
        return apiService.getAllInterests()
    }

    override suspend fun updateUserProfile(userId: Int, profileRequest: UserCreateRequest) {
        apiService.updateUserProfile(userId, profileRequest)
    }
    override suspend fun getBlockedUsers(userId: Int): List<BlockedUser> {
        return apiService.getBlockedUsers(userId)
    }

    override suspend fun unblockUser(blockerId: Int, blockedId: Int) {
        val response = apiService.unblockUser(blockerId, blockedId)
        if (!response.isSuccessful) {
            throw Exception("API greška pri odblokiranju: ${response.code()}")
        }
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