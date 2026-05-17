package com.example.myapplication

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

// --- Cấu trúc dữ liệu dùng chung cho chức năng Đấu trường ---

data class MatchmakingRequest(
    val userId: String = "",
    val timestamp: Long = 0,
    val status: String = "pending",
    val gameRoomId: String? = null, // ID của phòng đấu sau khi ghép cặp
    val challengerId: String? = null, // ID of the friend who is challenging
    val type: String = "random" // "random" or "friend"
)

data class Question(
    val questionText: String = "", 
    val answers: Map<String, String> = mapOf(), 
    val correctAnswer: String = "",
    val subject: String = "" // Thêm trường môn học
)

data class PlayerState(var score: Long = 0L, var hasAnswered: Boolean = false, val answer: String = "", var displayName: String = "")

data class GameRoom(
    val players: List<String> = emptyList(),
    val status: String = "pending", // pending, active, finished
    @ServerTimestamp val createdAt: Date? = null,
    val subject: String = "",
    val betAmount: Int = 0,
    val currentQuestionIndex: Int = 0,
    val playerStates: Map<String, PlayerState> = mapOf(),
    val questionIds: List<String> = emptyList() // List of question IDs for the match
)
