package com.example.bystudents4students.data.model.Map

import com.example.bystudents4students.data.model.FilterRequest

data class NearbyUsersRequest(
    val latitude: Double,
    val longitude: Double,
    val radiusKm: Double = 2.0,
    val filters: FilterRequest? = null
)