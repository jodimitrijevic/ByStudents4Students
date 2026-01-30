package com.example.bystudents4students.data.model.Report

import com.google.gson.annotations.SerializedName

data class CreateUserReportRequest(
    @SerializedName("reportedUserId")
    val reportedUserId: Int,

    @SerializedName("reason")
    val reason: String,

    @SerializedName("description")
    val description: String?
)