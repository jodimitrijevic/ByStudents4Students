package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.Interest

interface InterestRepository {
    suspend fun getAllInterests(): List<Interest>
}