package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.Interest

interface InterestRepository {
    suspend fun getAllInterests(): List<Interest>
    suspend fun getInterests(): List<Interest>
    suspend fun getInterestById(id: Int): Result<Interest>
}