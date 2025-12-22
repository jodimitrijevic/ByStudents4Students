package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.EmailRequest
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MessageResponse
import com.example.bystudents4students.data.model.PasswordRequest
import com.example.bystudents4students.data.model.RegistrationResponse
import com.example.bystudents4students.data.model.BlockedUser
import com.example.bystudents4students.data.model.FilterRequest
import com.example.bystudents4students.data.model.MeetingHistory
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.TokenResponse
import com.example.bystudents4students.data.model.UserCreateRequest
import com.example.bystudents4students.data.model.RecommendedUser
import retrofit2.Response
import java.io.File

interface UserRepository {
    suspend fun getStudyProgramsByFaculty(facultyId: Int): List<StudyProgram>
    suspend fun getAllInterests(): List<Interest>
    suspend fun updateUserProfile(userId: Int, profileRequest: UserCreateRequest, imageFile: File?): Response<Unit>
    suspend fun getUserProfile(userId: Int): UserProfile
    suspend fun registerEmail(email: String): Result<String>
    suspend fun checkEmail(email: String): Result<String>
    suspend fun register(passwordRequest: PasswordRequest): Result<RegistrationResponse>
    suspend fun login(email: String, password: String): Result<TokenResponse>
    suspend fun getBlockedUsers(userId: Int): List<BlockedUser>
    suspend fun unblockUser(blockerId: Int,blockedId: Int)
    suspend fun getMeetingHistory(userId: Int): List<MeetingHistory>
    suspend fun getMeetingDetails(meetingId: Int): MeetingHistoryDetails
    suspend fun getActiveMeetings(userId: Int): List<MeetingHistoryDetails>
    suspend fun getRecommendedUsers(userId: Int): List<RecommendedUser>
    suspend fun getFilteredRecommendedUsers(userId: Int, filters: FilterRequest): List<RecommendedUser>
}