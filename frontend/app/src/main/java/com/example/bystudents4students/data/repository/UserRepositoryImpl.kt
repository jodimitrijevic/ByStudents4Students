package com.example.bystudents4students.data.repository

import android.util.Log
import com.example.bystudents4students.data.api.ApiService
import com.example.bystudents4students.data.api.AuthApi
import com.example.bystudents4students.data.api.ReportApi
import com.example.bystudents4students.data.helpers.TokenManager
import com.example.bystudents4students.data.model.EmailRequest
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.data.model.PasswordRequest
import com.example.bystudents4students.data.model.RegistrationResponse
import com.example.bystudents4students.data.model.BlockedUserDto
import com.example.bystudents4students.data.model.TokenResponse
import com.example.bystudents4students.data.model.UserCreateRequest
import com.example.bystudents4students.di.AuthRetrofit
import com.example.bystudents4students.di.RegularRetrofit
import com.example.bystudents4students.data.model.FilterRequest
import com.example.bystudents4students.data.model.Map.LocationRequest
import com.example.bystudents4students.data.model.Map.NearbyUser
import com.example.bystudents4students.data.model.Map.NearbyUsersRequest
import com.example.bystudents4students.data.model.MessageResponse
import com.example.bystudents4students.data.model.RecommendedUser
import com.example.bystudents4students.data.model.RecommendedUsersResponse
import com.example.bystudents4students.data.model.Report.BanCheckResponse
import com.example.bystudents4students.data.model.Report.CreateUserReportRequest
import com.example.bystudents4students.data.model.Report.ReportResponse
import com.example.bystudents4students.data.model.Report.UserReportDTO
import com.example.bystudents4students.data.model.UserSearchRequest
import com.example.bystudents4students.data.model.UserStatusResponse
import com.example.bystudents4students.data.model.UserStatusUpdateDto
import com.example.bystudents4students.data.model.UserWithToken
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Response
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.tasks.await
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson


class UserRepositoryImpl @Inject constructor(
    @RegularRetrofit private val apiService: ApiService,
    @AuthRetrofit private val authService: AuthApi,
    @RegularRetrofit private val reportService: ReportApi,
    private val tokenManager: TokenManager,
    private val notificationRepository: NotificationRepository
) : UserRepository {
    override suspend fun getUserProfile(userId: Int): UserProfile {
        return apiService.getUserProfile(userId)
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
        data["status"] = profileRequest.status.toPart()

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
            val response = authService.registerEmail(EmailRequest(email))

            if (response.isSuccessful) {
                Result.success(response.body()!!.message)
            } else {
                val errorJson = response.errorBody()?.string()
                val message = try {
                    Gson().fromJson(errorJson, MessageResponse::class.java).message
                } catch (e: Exception) {
                    "Došlo je do greške"
                }
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun checkEmail(email: String): Result<String> {
        return try {
            val response = authService.checkEmail(email)

            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "")
            } else {
                val errorBody = response.errorBody()?.string()
                val message = try {
                    org.json.JSONObject(errorBody).getString("message")
                } catch (e: Exception) {
                    "Greška na serveru"
                }
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun checkEmailWithStatus(email: String): Result<UserStatusResponse> {
        return try {
            val response = authService.checkEmailWithStatus(email)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Prazan odgovor servera"))
                }
            } else {
                val errorBody = response.errorBody()?.string()
                val message = try {
                    org.json.JSONObject(errorBody).getString("message")
                } catch (e: Exception) {
                    "Greška na serveru: ${response.code()}"
                }
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(passwordRequest: PasswordRequest): Result<RegistrationResponse>{
        return try {
            val resp: Response<RegistrationResponse> = authService.register(passwordRequest)

            if (resp.isSuccessful) {
                val body = resp.body()
                if (body != null) {
//                    tokenManager.saveTokens(
//                        accessToken = body.accessToken,
//                        refreshToken = body.refreshToken,
//                        userId = body.id
//                    )
//                    syncFcmToken(body.id)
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

//    override suspend fun login(email: String, password: String): Result<TokenResponse> {
//        return try {
//            val loginRequest = PasswordRequest(
//                Email = email,
//                PasswordHash = password
//            )
//            val response = authService.login(loginRequest)
//
//            if (response.isSuccessful) {
//                val body = response.body()
//                if (body != null) {
//                    if(body.accessToken != null && body.refreshToken != null && body.userId != null) {
//                        tokenManager.saveTokens(
//                            accessToken = body.accessToken,
//                            refreshToken = body.refreshToken,
//                            userId = body.userId
//                        )
//                        syncFcmToken(body.userId)
//                        Result.success(body)
//                    }else{Result.failure(Exception("Empty response body"))}
//                } else {
//                    Result.failure(Exception("Empty response body"))
//                }
//            } else {
//                val errorBody = response.errorBody()?.string()
//
//                if (response.code() == 403) {
//                    Result.failure(Exception("BANNED_403"))
//                } else {
//                    Result.failure(Exception(errorBody ?: "Login failed"))
//                }
//            }
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }

    override suspend fun login(email: String, password: String): Result<TokenResponse> {
        return try {
            val loginRequest = PasswordRequest(
                Email = email,
                PasswordHash = password
            )
            val response = authService.login(loginRequest)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    if (body.accessToken != null && body.refreshToken != null && body.userId != null) {
                        tokenManager.saveTokens(
                            accessToken = body.accessToken,
                            refreshToken = body.refreshToken,
                            userId = body.userId
                        )
                        syncFcmToken(body.userId)
                        Result.success(body)
                    } else {
                        Result.failure(Exception("Podaci u odgovoru su nepotpuni"))
                    }
                } else {
                    Result.failure(Exception("Prazan odgovor servera"))
                }
            } else {
                val errorBody = response.errorBody()?.string()
                val message = try {
                    val json = org.json.JSONObject(errorBody)
                    if (json.has("message")) json.getString("message")
                    else if (json.has("Message")) json.getString("Message")
                    else "Došlo je do greške: ${response.code()}"
                } catch (e: Exception) {
                    "Greška na serveru: ${response.code()}"
                }

                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    override suspend fun getRecommendedUsers(userId: Int): List<RecommendedUser> {
        return try {
            apiService.getRecommendedUsers(userId)
        } catch (e: Exception) {
            throw Exception("Greška pri učitavanju preporuka", e)
        }
    }
    override suspend fun getFilteredRecommendedUsers(
        userId: Int,
        filter: FilterRequest
    ): List<RecommendedUser> {
        return try {
            apiService.getFilteredRecommendedUsers(userId, filter)
        } catch (e: Exception) {
            throw Exception("Greška pri filtriranju preporuka", e)
        }
    }

    override suspend fun getBlockedUsers(userId: Int): Result<List<BlockedUserDto>> =
        runCatching {
            apiService.getBlockedUsers(userId)
        }

    override suspend fun getUsersWhoBlockedMe(userId: Int): Result<List<BlockedUserDto>> =
        runCatching {
            apiService.getUsersWhoBlockedMe(userId)
        }

    override suspend fun unblockUser(userId: Int, blockedUserId: Int): Result<Unit> {
        return try {
            val response = apiService.unblockUser(userId, blockedUserId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Greška: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun blockUser(userId: Int, blockedUserId: Int): Result<Unit> {
        return try {
            val response = apiService.blockUser(userId, blockedUserId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Neuspešno blokiranje korisnika: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private suspend fun syncFcmToken(userId: Int) {
        try {
            val token = FirebaseMessaging.getInstance().token.await()
            notificationRepository.updateFcmToken(userId, token)

            Log.d("FCM_SYNC", "Token uspešno sinhronizovan za usera: $userId")
        } catch (e: Exception) {
            Log.e("FCM_SYNC", "Greška pri sinhronizaciji tokena: ${e.message}")
        }
    }

    override suspend fun logoutFromServer(userId: Int): Result<Unit> {
        return try {
            val accessToken = tokenManager.getAccessToken()

            val response = authService.logout(
                token = "Bearer $accessToken",
                userId = userId
            )

            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Server je vratio grešku: ${response.code()}"))
            }
        }catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getNearbyUsers(
        userId: Int,
        request: NearbyUsersRequest
    ): List<NearbyUser> {
        return try {
            apiService.getNearbyUsers(userId, request)
        } catch (e: Exception) {
            throw Exception("Greška pri učitavanju korisnika u blizini", e)
        }
    }

    override suspend fun updateUserLocation(
        userId: Int,
        latitude: Double,
        longitude: Double
    ): Result<Unit> {
        return try {
            val response = apiService.updateUserLocation(
                userId,
                LocationRequest(latitude, longitude)
            )
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Neuspešno ažuriranje lokacije"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    override suspend fun getRankedPartners(
        currentUserId: Int,
        activityTypeId: Int,
        interestId: Int?,
        gender: String,
        meetingId: Int
    ): RecommendedUsersResponse {
        return try {
            apiService.getRankedPartners(
                currentUserId = currentUserId,
                activityTypeId = activityTypeId,
                interestId = interestId,
                gender = gender,
                meetingId = meetingId
            )
        } catch (e: Exception) {
            Log.e("UserRepository", "Greška: ${e.message}")
            throw Exception("Greška pri učitavanju rangiranih partnera", e)
        }
    }
    override suspend fun updateActivityStatus(userId: Int, status: String) {
        val dto = UserStatusUpdateDto(status = status)
        val response = apiService.updateActivityStatus(userId, dto)
        if (!response.isSuccessful) {
            throw Exception("Greška pri ažuriranju statusa aktivnosti: ${response.code()} ${response.message()}")
        }
    }
    override suspend fun searchUsersByName(
        currentUserId: Int,
        query: String,
        filters: FilterRequest?
    ): List<RecommendedUser> {
        return apiService.searchUsersByName(UserSearchRequest(currentUserId, query, filters))
    }

    override suspend fun updateUserProfileWithToken(
        userId: Int,
        profileRequest: UserCreateRequest,
        imageFile: File?
    ): Result<UserWithToken> {

        return try {
            fun String.toPart(): RequestBody =
                RequestBody.create("text/plain".toMediaTypeOrNull(), this)

            val data = mutableMapOf<String, RequestBody>()

            data["firstName"] = profileRequest.firstName.toPart()
            data["lastName"] = profileRequest.lastName.toPart()
            profileRequest.studyProgramId?.let { data["studyProgramId"] = it.toString().toPart() }
            data["studyYear"] = profileRequest.studyYear.toString().toPart()
            data["studyLevel"] = profileRequest.studyLevel.toPart()
            profileRequest.gender?.let { data["gender"] = it.toPart() }
            data["status"] = profileRequest.status.toPart()

            profileRequest.interestIds.forEachIndexed { index, interestId ->
                data["interestIds[$index]"] = interestId.toString().toPart()
            }

            val imagePart = imageFile?.let {
                val requestFile = it.asRequestBody("image/jpeg".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("profileImage", it.name, requestFile)
            }
            val response = apiService.updateUserProfileWithToken(userId, data, imagePart)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.accessToken != null && body.refreshToken != null) {

                    tokenManager.saveTokens(
                        accessToken = body.accessToken,
                        refreshToken = body.refreshToken,
                        userId = body.id
                    )

                    syncFcmToken(body.id)

                    Result.success(body)
                } else {
                    Result.failure(Exception("Greška: Server nije vratio tokene."))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Greška pri čuvanju profila"
                Result.failure(Exception(errorMsg))
            }
        }catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun reportUser(
        reportedUserId: Int,
        reason: String,
        description: String
    ): Result<ReportResponse> {
        return try {
            val request = CreateUserReportRequest(
                reportedUserId = reportedUserId,
                reason = reason,
                description = description.ifEmpty { null }
            )

            val response = reportService.reportUser(request)

            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Prazna response"))
            } else {
                val errorMessage = when (response.code()) {
                    400 -> "Već ste prijavili korisnika"
                    404 -> "Korisnik nije pronađen"
                    else -> "Greška: ${response.code()}"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getReportsByUserId(userId: Int): Result<List<UserReportDTO>> {
        return try {
            val response = reportService.getReportsByUserId(userId)

            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun checkEmailBlocked(email: String): Result<BanCheckResponse> {
        return try {
            val response = reportService.checkEmailBlocked(email)

            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Prazna response"))
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun isUserBanned(userId: Int): Result<Boolean> {
        return try {
            val response = apiService.checkIfBanned(userId)
            if (response.isSuccessful) {
                Result.success(response.body() ?: false)
            } else {
                Result.failure(Exception("Greška na serveru: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}