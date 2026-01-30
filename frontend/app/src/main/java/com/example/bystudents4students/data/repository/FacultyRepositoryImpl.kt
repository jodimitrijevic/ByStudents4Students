package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.FacultyApi
import com.example.bystudents4students.data.api.InterestApi
import com.example.bystudents4students.data.model.Faculty
import com.example.bystudents4students.di.RegularRetrofit
import javax.inject.Inject

class FacultyRepositoryImpl @Inject constructor(
    @RegularRetrofit private val facultyApi : FacultyApi
) : FacultyRepository  {
    override suspend fun getAllFaculties(): List<Faculty> {
        return facultyApi.getAllFaculties()
    }
    override suspend fun getFacultiesByUniversity(universityId: Int): List<Faculty> {
        return facultyApi.getFacultiesByUniversity(universityId)
    }
}