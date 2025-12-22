package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.Interest
import retrofit2.http.GET

interface InterestApi {
    @GET("Interest")
    suspend fun getAllInterests(): List<Interest>
}