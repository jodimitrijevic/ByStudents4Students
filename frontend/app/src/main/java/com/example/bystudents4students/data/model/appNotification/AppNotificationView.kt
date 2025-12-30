package com.example.bystudents4students.data.model.appNotification

data class AppNotificationView (
    var id : Int,
    var receiverId : Int,
    var senderId : Int,
    var meetingId : Int ?,
    var title : String,
    var message : String,
    var type : String,
    var isRead : Boolean ?,
    var isActioned : Boolean ?,
    var createdAt : String ?
)