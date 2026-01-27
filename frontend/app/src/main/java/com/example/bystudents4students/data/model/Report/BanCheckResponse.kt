package com.example.bystudents4students.data.model.Report
import com.google.gson.annotations.SerializedName

data class BanCheckResponse(
    @SerializedName("isEmailBlocked")
    val isEmailBlocked: Boolean,

    @SerializedName("reason")
    val reason: String?,

    @SerializedName("blockedAt")
    val blockedAt: String?
)