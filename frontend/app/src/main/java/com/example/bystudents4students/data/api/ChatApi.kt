package com.example.bystudents4students.data.api

import com.example.bystudents4students.data.model.Chat.*
import retrofit2.Response
import retrofit2.http.*

interface ChatApi {
    @GET("api/Chat/my-chats")
    suspend fun getMyChats(): Response<List<ChatListItem>>

    @GET("api/Chat/meeting/{meetingId}")
    suspend fun getChatDetails(@Path("meetingId") meetingId: Int): Response<ChatDetails>

    @GET("api/Chat/meeting/{meetingId}/messages")
    suspend fun getMessages(
        @Path("meetingId") meetingId: Int,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 50
    ): Response<List<ChatMessage>>

    @POST("api/Chat/leave")
    suspend fun leaveChat(@Body request: LeaveChatRequest): Response<Map<String, String>>
}