package com.example.bystudents4students.data.repository

import android.util.Log
import com.example.bystudents4students.data.api.MeetingApi
import com.example.bystudents4students.data.model.Faculty
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.InviteRequest
import com.example.bystudents4students.data.model.MeetingCreateRequest
import com.example.bystudents4students.data.model.MeetingParticipantDto
import com.example.bystudents4students.data.model.MeetingUpdateDto
import com.example.bystudents4students.data.model.MeetingUpdateResponse
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.Subject
import com.example.bystudents4students.data.model.University
import com.example.bystudents4students.data.model.MeetingHistory
import com.example.bystudents4students.data.model.MeetingHistoryDetails
import com.example.bystudents4students.data.model.MeetingViewDto
import com.example.bystudents4students.data.model.RecommendedMeetingDto
import com.example.bystudents4students.data.model.RecommendedMeetingFilter
import com.example.bystudents4students.di.RegularRetrofit
import retrofit2.Response
import javax.inject.Inject

class MeetingRepositoryImpl @Inject constructor(
    @RegularRetrofit private val apiService: MeetingApi
) : MeetingRepository {

    override suspend fun createMeeting(request: MeetingCreateRequest): Response<Int> {
        return apiService.createMeeting(request)
    }

    override suspend fun deleteMeeting(id: Int): Boolean {
        apiService.deleteMeeting(id)
        return true
    }

    override suspend fun getMeetingById(id: Int): Result<MeetingUpdateResponse> =
        runCatching { apiService.getMeetingById(id) }

    override suspend fun updateMeeting(id: Int, dto: MeetingUpdateDto): Result<Unit> {
        return try {
            Log.d("MeetingRepository", "Poziv updateMeeting za id=$id sa dto=$dto")
            val response = apiService.updateMeeting(id, dto)
            Log.d("MeetingRepository", "Response: ${response.code()} - ${response.message()}")
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Log.e("MeetingRepository", "Greška pri updateMeeting", e)
            Result.failure(e)
        }
    }

    override suspend fun getMeetingParticipants(meetingId: Int): Result<List<MeetingParticipantDto>> {
        return try {
            Result.success(apiService.getMeetingParticipants(meetingId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeParticipant(meetingId: Int, userId: Int): Result<Unit> {
        return try {
            val response = apiService.removeParticipant(meetingId, userId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Neuspelo brisanje učesnika. Pokušajte ponovo kasnije."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Greška u komunikaciji sa serverom. Proverite konekciju."))
        }
    }
    override suspend fun getMeetingHistory(userId: Int): List<MeetingHistory> {
        return apiService.getMeetingHistory(userId)
    }

    override suspend fun getMeetingHistoryDetails(meetingId: Int): MeetingHistoryDetails {
        return apiService.getMeetingHistoryDetails(meetingId)
    }

    override suspend fun getMeetingDetails(meetingId: Int): MeetingViewDto {
        return apiService.getMeetingDetails(meetingId)
    }

    override suspend fun getMeetingDetails2(meetingId: Int): MeetingHistoryDetails {
        return apiService.getMeetingDetails2(meetingId)
    }

    override suspend fun getActiveMeetings(userId: Int): List<MeetingViewDto> {
        return apiService.getActiveMeetings(userId)
    }

    override suspend fun getMeetingRequests(meetingId: Int): Result<List<MeetingParticipantDto>>{
        return try {
            Result.success(apiService.getMeetingRequests(meetingId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeRequest( meetingId: Int, userId: Int): Result<Unit> {
        return try {
            val response = apiService.removeRequest(meetingId, userId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Neuspelo brisanje zahteva. Pokušajte ponovo kasnije."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Greška u komunikaciji sa serverom. Proverite konekciju."))
        }
    }

    override suspend fun getRecommendedMeetings(userId: Int): List<RecommendedMeetingDto> {
        return apiService.getRecommendedMeetings(userId)
    }

    override suspend fun getFilteredRecommendedMeetings(
        userId: Int,
        filters: RecommendedMeetingFilter
    ): List<RecommendedMeetingDto> {
        return apiService.getFilteredRecommendedMeetings(userId, filters)
    }
    override suspend fun isUserMember(meetingId: Int): Result<Boolean> {
        return try {
            val response = apiService.isUserMember(meetingId)
            if (response.isSuccessful) Result.success(response.body() ?: false)
            else Result.failure(Exception("Greška pri proveri članstva"))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun joinPublicMeeting(meetingId: Int): Result<Unit> {
        return try {
            val response = apiService.joinPublicMeeting(meetingId)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Neuspešna prijava: ${response.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    override suspend fun joinPrivateMeeting(meetingId: Int): Result<Unit> {
        return try {
            val response = apiService.joinPrivateMeeting(meetingId)

            if (response.isSuccessful) {
                Log.d("MeetingRepo", "JoinPrivateMeeting SUCCESS for meetingId: $meetingId")
                Result.success(Unit)
            } else {
                val errorBody = response.errorBody()?.string()

                val errorMessage = try {
                    val jsonObject = org.json.JSONObject(errorBody ?: "")
                    jsonObject.getString("message")
                } catch (e: Exception) {
                    "Greška na serveru (${response.code()})"
                }

                Log.e("MeetingRepo", "JoinPrivateMeeting FAILED: $errorMessage")

                Result.failure(Exception(errorMessage))

            }
        } catch (e: Exception) {
            Log.e("MeetingRepo", "Exception in joinPrivateMeeting: ${e.message}", e)
            Result.failure(e)
        }
    }
    override suspend fun inviteUsers(meetingId: Int, userIds: List<Int>): Result<Unit> {
        return try {
            val response = apiService.inviteUsers(InviteRequest(meetingId, userIds))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Greška na serveru: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}