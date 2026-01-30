package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.CityApi
import com.example.bystudents4students.data.model.City
import com.example.bystudents4students.di.RegularRetrofit
import javax.inject.Inject

class CityRepositoryImpl  @Inject constructor(
    @RegularRetrofit private val cityApi : CityApi
) : CityRepository  {
    override suspend fun getAllCities(): List<City> {
        return cityApi.getCities()
    }

    override suspend fun getCityById(cityId: Int): City {
        return cityApi.getCityById(cityId)
    }

}