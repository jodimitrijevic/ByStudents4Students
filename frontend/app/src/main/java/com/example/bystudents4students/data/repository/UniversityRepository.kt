package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.University

interface UniversityRepository {
    suspend fun getUniversities(): List<University>
}