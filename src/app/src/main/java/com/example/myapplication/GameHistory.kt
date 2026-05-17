package com.example.myapplication

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class GameHistory(
    val playerIds: List<String> = emptyList(),
    val winnerId: String = "",
    val loserId: String = "",
    val isDraw: Boolean = false,
    val betAmount: Long = 0,
    val subject: String = "",
    @ServerTimestamp val timestamp: Date? = null,
    val type: String = "", // Loại trận đấu (ví dụ: "ai_competition")
    val score: Long = 0 // Điểm số (cho chế độ AI)
)
