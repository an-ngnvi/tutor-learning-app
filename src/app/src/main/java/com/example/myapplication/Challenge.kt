package com.example.myapplication

data class Challenge(
    val challengerId: String = "",
    val challengerName: String = "", // Thêm tên để hiển thị trên thông báo
    val betAmount: Int = 0,
    val subject: String = "Daily Life",
    var status: String = "pending", // pending, accepted, rejected
    val timestamp: Long = 0L, // Sửa thành Long và có giá trị mặc định
    var matchId: String? = null // ID của trận đấu sau khi được chấp nhận
)
