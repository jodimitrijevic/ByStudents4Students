package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.BlockedUserDto
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MeetingHistory
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.RecommendedUser
import com.example.bystudents4students.data.model.City
import com.example.bystudents4students.data.model.University
import com.example.bystudents4students.data.model.Faculty
import com.example.bystudents4students.data.model.Subject
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.Path
import com.example.bystudents4students.data.model.FilterRequest
import com.example.bystudents4students.data.model.Map.LocationRequest
import com.example.bystudents4students.data.model.Map.NearbyUser
import com.example.bystudents4students.data.model.Map.NearbyUsersRequest
import com.example.bystudents4students.data.model.RecommendedUsersResponse
import com.example.bystudents4students.data.model.UserSearchRequest
import retrofit2.http.Query
import com.example.bystudents4students.data.model.UserStatusUpdateDto
import com.example.bystudents4students.data.model.UserWithToken

interface ApiService {
    @Multipart
    @PUT("User/{id}")
    suspend fun updateUserProfile(
        @Path("id") userId: Int,
        @PartMap data: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part profileImage: MultipartBody.Part?
    ): Response<Unit>

    @GET("User/{id}")
    suspend fun getUserProfile(@Path("id") userId: Int): UserProfile

    @GET("Meeting/history/{userId}")
    suspend fun getMeetingHistory(@Path("userId") userId: Int): List<MeetingHistory>

    @GET("Meeting/active/{userId}")
    suspend fun getActiveMeetings(@Path("userId") userId: Int): List<MeetingHistoryDetails>

    @GET("Meeting/{id}")
    suspend fun getMeetingDetails(@Path("id") meetingId: Int): MeetingHistoryDetails

    @GET("User/{userId}/recommended")
    suspend fun getRecommendedUsers(
        @Path("userId") userId: Int
    ): List<RecommendedUser>

    @GET("Faculty/by-university/{universityId}")
    suspend fun getFacultiesByUniversity(
        @Path("universityId") universityId: Int
    ): List<Faculty>

    @GET("StudyProgram/faculty/{facultyId}")
    suspend fun getStudyProgramsByFaculty(
        @Path("facultyId") facultyId: Int
    ): List<StudyProgram>

    @GET("Subject/by-study-program/{studyProgramId}")
    suspend fun getSubjectsByStudyProgram(
        @Path("studyProgramId") studyProgramId: Int
    ): List<Subject>

    @GET("Interest/category/{categoryId}")
    suspend fun getActivityTypes(
        @Path("categoryId") categoryId: Int
    ): List<Interest>

    @POST("User/{userId}/recommended/filter")
    suspend fun getFilteredRecommendedUsers(
        @Path("userId") userId: Int,
        @Body filter: FilterRequest
    ): List<RecommendedUser>

    @GET("User/{userId}/blocked")
    suspend fun getBlockedUsers(
        @Path("userId") userId: Int
    ): List<BlockedUserDto>

    @GET("User/{userId}/blockers")
    suspend fun getUsersWhoBlockedMe(
        @Path("userId") userId: Int
    ): List<BlockedUserDto>

    @DELETE("User/{userId}/blocked/{blockedUserId}")
    suspend fun unblockUser(
        @Path("userId") userId: Int,
        @Path("blockedUserId") blockedUserId: Int
    ): Response<Unit>

    @POST("User/{userId}/blocked/{blockedUserId}")
    suspend fun blockUser(
        @Path("userId") userId: Int,
        @Path("blockedUserId") blockedUserId: Int
    ): Response<Unit>

    @POST("User/{userId}/nearby")
    suspend fun getNearbyUsers(
        @Path("userId") userId: Int,
        @Body request: NearbyUsersRequest
    ): List<NearbyUser>

    @PUT("User/{userId}/location")
    suspend fun updateUserLocation(
        @Path("userId") userId: Int,
        @Body location: LocationRequest
    ): Response<Unit>

    @GET("User/recommend-partners")
    suspend fun getRankedPartners(
        @Query("currentUserId") currentUserId: Int,
        @Query("activityTypeId") activityTypeId: Int,
        @Query("interestId") interestId: Int?,
        @Query("gender") gender: String,
        @Query("meetingId") meetingId: Int
    ): RecommendedUsersResponse

    @PUT("User/{id}/activity-status")
    suspend fun updateActivityStatus(
        @Path("id") userId: Int,
        @Body statusUpdate: UserStatusUpdateDto
    ): Response<Unit>

    @POST("User/search")
    suspend fun searchUsersByName(
        @Body request: UserSearchRequest
    ): List<RecommendedUser>

    @Multipart
    @PUT("User/create-profile/{id}")
    suspend fun updateUserProfileWithToken(
        @Path("id") userId: Int,
        @PartMap data: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part profileImage: MultipartBody.Part?,
    ): Response<UserWithToken>

    @GET("User/{id}/is-banned")
    suspend fun checkIfBanned(@Path("id") userId: Int): Response<Boolean>
}