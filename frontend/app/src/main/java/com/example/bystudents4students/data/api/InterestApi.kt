package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.Interest
import retrofit2.http.GET
import retrofit2.http.Path

interface InterestApi {
    @GET("Interest")
    suspend fun getAllInterests(): List<Interest>

    @GET("Interest/{id}")
    suspend fun getInterestById(@Path("id") id: Int): Interest
}