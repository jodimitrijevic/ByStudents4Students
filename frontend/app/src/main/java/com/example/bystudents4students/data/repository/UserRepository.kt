package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.ApiService
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.UserCreateRequest

class UserRepository(private val apiService: ApiService) {
    suspend fun getStudyProgramsByFaculty(facultyId: Int): List<StudyProgram> {
        return apiService.getStudyProgramsByFaculty(facultyId)
    }

    suspend fun getAllInterests(): List<Interest> {
        return apiService.getAllInterests()
    }

    suspend fun updateUserProfile(userId: Int, profileRequest: UserCreateRequest) {
        apiService.updateUserProfile(userId, profileRequest)
    }
}