package com.example.bystudents4students.data.repository
import com.example.bystudents4students.data.model.City

interface CityRepository {
    suspend fun getAllCities(): List<City>
    suspend fun getCityById(cityId: Int): City
}