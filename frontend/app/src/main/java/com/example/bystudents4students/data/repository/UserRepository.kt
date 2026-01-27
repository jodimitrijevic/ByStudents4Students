package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.data.model.PasswordRequest
import com.example.bystudents4students.data.model.RegistrationResponse
import com.example.bystudents4students.data.model.BlockedUserDto
import com.example.bystudents4students.data.model.FilterRequest
import com.example.bystudents4students.data.model.Map.NearbyUser
import com.example.bystudents4students.data.model.Map.NearbyUsersRequest
import com.example.bystudents4students.data.model.TokenResponse
import com.example.bystudents4students.data.model.UserCreateRequest
import com.example.bystudents4students.data.model.RecommendedUser
import com.example.bystudents4students.data.model.RecommendedUsersResponse
import com.example.bystudents4students.data.model.Report.BanCheckResponse
import com.example.bystudents4students.data.model.Report.ReportResponse
import com.example.bystudents4students.data.model.Report.UserReportDTO
import retrofit2.Response
import java.io.File

interface UserRepository {

    suspend fun updateUserProfile(userId: Int, profileRequest: UserCreateRequest, imageFile: File?): Response<Unit>
    suspend fun getUserProfile(userId: Int): UserProfile
    suspend fun registerEmail(email: String): Result<String>
    suspend fun checkEmail(email: String): Result<String>
    suspend fun register(passwordRequest: PasswordRequest): Result<RegistrationResponse>
    suspend fun login(email: String, password: String): Result<TokenResponse>
    suspend fun getRecommendedUsers(userId: Int): List<RecommendedUser>
    suspend fun getFilteredRecommendedUsers(userId: Int, filters: FilterRequest): List<RecommendedUser>
    suspend fun getBlockedUsers(userId: Int): Result<List<BlockedUserDto>>
    suspend fun getUsersWhoBlockedMe(userId: Int): Result<List<BlockedUserDto>>
    suspend fun unblockUser(userId: Int, blockedUserId: Int): Result<Unit>
    suspend fun blockUser(userId: Int, blockedUserId: Int): Result<Unit>
    suspend fun logoutFromServer(userId: Int): Result<Unit>
    suspend fun getNearbyUsers(userId: Int, request: NearbyUsersRequest): List<NearbyUser>
    suspend fun updateUserLocation(userId: Int, latitude: Double, longitude: Double): Result<Unit>

    suspend fun getRankedPartners(currentUserId: Int,activityTypeId: Int, interestId: Int?, gender: String,meetingId: Int): RecommendedUsersResponse
    suspend fun updateActivityStatus(userId: Int, status: String)
    suspend fun searchUsersByName(userId: Int, query: String): List<RecommendedUser>
    suspend fun reportUser(
        reportedUserId: Int,
        reason: String,
        description: String
    ): Result<ReportResponse>

    suspend fun getReportsByUserId(userId: Int): Result<List<UserReportDTO>>
    suspend fun checkEmailBlocked(email: String): Result<BanCheckResponse>

}