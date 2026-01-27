package com.example.bystudents4students.data.model.Report
import com.google.gson.annotations.SerializedName

data class UserReportDTO(
    @SerializedName("id")
    val id: Int,

    @SerializedName("reporterUserId")
    val reporterUserId: Int,

    @SerializedName("reporterName")
    val reporterName: String,

    @SerializedName("reportedUserId")
    val reportedUserId: Int,

    @SerializedName("reportedUserName")
    val reportedUserName: String,

    @SerializedName("reason")
    val reason: String,

    @SerializedName("description")
    val description: String?,

    @SerializedName("createdAt")
    val createdAt: String
)