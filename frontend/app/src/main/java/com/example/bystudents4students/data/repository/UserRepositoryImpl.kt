package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.ApiService
import com.example.bystudents4students.data.model.UserProfile
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.UserCreateRequest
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
}