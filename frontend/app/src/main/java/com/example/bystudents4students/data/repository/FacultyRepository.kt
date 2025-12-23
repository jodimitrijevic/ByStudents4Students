package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.Faculty

interface FacultyRepository {
    suspend fun getAllFaculties(): List<Faculty>
    suspend fun getFacultiesByUniversity(universityId: Int): List<Faculty>
}