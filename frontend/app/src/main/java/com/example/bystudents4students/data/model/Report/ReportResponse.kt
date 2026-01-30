package com.example.bystudents4students.data.model.Report
import com.google.gson.annotations.SerializedName

data class ReportResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("totalReports")
    val totalReports: Int,

    @SerializedName("userBanned")
    val userBanned: Boolean
)