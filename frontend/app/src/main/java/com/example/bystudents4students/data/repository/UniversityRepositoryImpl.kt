package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.SubjectApi
import com.example.bystudents4students.data.api.UniversityApi
import com.example.bystudents4students.data.model.University
import com.example.bystudents4students.di.RegularRetrofit
import javax.inject.Inject

class UniversityRepositoryImpl  @Inject constructor(
    @RegularRetrofit private val universityApi: UniversityApi
) : UniversityRepository  {

    override suspend fun getUniversities(): List<University> {
        return universityApi.getUniversities()
    }
}