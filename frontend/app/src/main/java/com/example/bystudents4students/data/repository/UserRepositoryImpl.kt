package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.ApiService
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
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Response
import java.io.File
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

    override suspend fun updateUserProfile(
        userId: Int,
        profileRequest: UserCreateRequest,
        imageFile: File?
    ): Response<Unit> {

        fun String.toPart(): RequestBody =
            RequestBody.create("text/plain".toMediaTypeOrNull(), this)

        val data = mutableMapOf<String, RequestBody>()

        data["firstName"] = profileRequest.firstName.toPart()
        data["lastName"] = profileRequest.lastName.toPart()
        profileRequest.studyProgramId?.let { data["studyProgramId"] = it.toString().toPart() }
        data["studyYear"] = profileRequest.studyYear.toString().toPart()
        data["studyLevel"] = profileRequest.studyLevel.toPart()
        profileRequest.gender?.let { data["gender"] = it.toPart() }

        profileRequest.interestIds.forEachIndexed { index, interestId ->
            data["interestIds[$index]"] = interestId.toString().toPart()
        }

        val imagePart = imageFile?.let {
            val requestFile = it.asRequestBody("image/jpeg".toMediaTypeOrNull())
            MultipartBody.Part.createFormData("profileImage", it.name, requestFile)
        }

        return apiService.updateUserProfile(
            userId,
            data,
            imagePart
        )
    }

    override suspend fun registerEmail(email: String): Result<String> {
        return try {
            val response = apiService.registerEmail(EmailRequest(email))

            if (response.isSuccessful) {
                Result.success(response.body()!!.message)
            } else {
                Result.failure(
                    Exception(response.errorBody()?.string() ?: "Request failed")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun checkEmail(email: String): Result<String> {
        return try {
            val response = apiService.checkEmail(email)

            if (response.isSuccessful) {
                Result.success(response.body()!!.message)
            } else {
                Result.failure(
                    Exception(response.errorBody()?.string() ?: "Request failed")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(passwordRequest: PasswordRequest): Result<RegistrationResponse>{
        return try {
            val resp: Response<RegistrationResponse> = apiService.register(passwordRequest)

            if (resp.isSuccessful) {
                val body = resp.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Empty response body"))
                }
            } else {
                Result.failure(
                    Exception(
                        resp.errorBody()?.string()
                            ?: "Registration failed"
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun login(email: String, password: String): Result<TokenResponse> {
        return try {
            val loginRequest = PasswordRequest(
                Email = email,
                PasswordHash = password
            )
            val response = apiService.login(loginRequest)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Empty response body"))
                }
            } else {
                val errorBody = response.errorBody()?.string()
                Result.failure(Exception(errorBody ?: "Login failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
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

    override suspend fun getRecommendedUsers(userId: Int): List<RecommendedUser>{
        return apiService.getRecommendedUsers(userId);
    }
    override suspend fun getFilteredRecommendedUsers(
        userId: Int,
        filter: FilterRequest
    ): List<RecommendedUser> {
        return apiService.getFilteredRecommendedUsers(
            userId = userId,
            filter = filter
        )
    }
}