package com.example.bystudents4students.data.model

data class RecommendedMeetingDto(
    val id: Int,
    val title: String,
    val type: String,
    val subject: String?, 
    val location: String,
    val date: String,         
    val timeFrom: String,     
    val timeTo: String,       
    val participantCount: Int
)