package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.City
import com.example.bystudents4students.data.model.Faculty
import retrofit2.http.GET
import retrofit2.http.Path

interface CityApi {
    @GET("City")
    suspend fun getCities(): List<City>

    @GET("City/{id}")
    suspend fun getCityById(@Path("id") id: Int): City
}