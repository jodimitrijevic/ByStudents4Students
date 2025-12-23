package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.InterestApi
import com.example.bystudents4students.data.api.StudyProgramApi
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.di.RegularRetrofit
import javax.inject.Inject

class InterestRepositoryImpl  @Inject constructor(
    @RegularRetrofit private val interestApi : InterestApi
) : InterestRepository  {

    override suspend fun getAllInterests(): List<Interest> {
        return interestApi.getAllInterests()
    }
    override suspend fun getInterests(): List<Interest> {
        return interestApi.getAllInterests()
    }
    override suspend fun getInterestById(id: Int): Result<Interest> =
        runCatching { interestApi.getInterestById(id) }
}