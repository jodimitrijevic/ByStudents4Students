package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.Report.BanCheckResponse
import com.example.bystudents4students.data.model.Report.CreateUserReportRequest
import com.example.bystudents4students.data.model.Report.ReportResponse
import com.example.bystudents4students.data.model.Report.UserReportDTO
import retrofit2.Response
import retrofit2.http.*

interface ReportApi {

    @POST("UserReport")
    suspend fun reportUser(
        @Body request: CreateUserReportRequest
    ): Response<ReportResponse>

    @GET("UserReport/user/{userId}")
    suspend fun getReportsByUserId(
        @Path("userId") userId: Int
    ): Response<List<UserReportDTO>>

    @GET("UserReport/check-email/{email}")
    suspend fun checkEmailBlocked(
        @Path("email") email: String
    ): Response<BanCheckResponse>
}