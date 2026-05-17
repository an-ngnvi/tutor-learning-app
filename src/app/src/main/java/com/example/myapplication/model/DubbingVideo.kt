package com.example.myapplication.model

data class DubbingVideo(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val videoUrl: String = "", // URL video gốc (không có tiếng hoặc có tiếng mẫu)
    val thumbnailUrl: String = "",
    val level: String = "Easy",
    val duration: Int = 0 // Seconds
)
