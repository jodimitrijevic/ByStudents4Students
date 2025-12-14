package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.ApiService
import com.example.bystudents4students.data.model.EmailRequest
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.MessageResponse
import com.example.bystudents4students.data.model.PasswordRequest
import com.example.bystudents4students.data.model.RegistrationResponse
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.UserCreateRequest
import javax.inject.Inject
import retrofit2.Response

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
}