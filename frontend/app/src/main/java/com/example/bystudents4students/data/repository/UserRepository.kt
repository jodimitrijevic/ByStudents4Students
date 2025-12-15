package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.BlockedUser
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MeetingHistory
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.UserCreateRequest

interface UserRepository {
    suspend fun getStudyProgramsByFaculty(facultyId: Int): List<StudyProgram>
    suspend fun getAllInterests(): List<Interest>
    suspend fun updateUserProfile(userId: Int, profileRequest: UserCreateRequest)
    suspend fun getUserProfile(userId: Int): UserProfile
    suspend fun getBlockedUsers(userId: Int): List<BlockedUser>
    suspend fun unblockUser(blockerId: Int,blockedId: Int)
    suspend fun getMeetingHistory(userId: Int): List<MeetingHistory>
    suspend fun getMeetingDetails(meetingId: Int): MeetingHistoryDetails
    suspend fun getActiveMeetings(userId: Int): List<MeetingHistoryDetails>
}