package com.example.myapplication

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class FriendMatch(
    val playerIds: List<String> = emptyList(),
    val betAmount: Int = 0,
    val scores: Map<String, Long> = emptyMap(), // Map<userId, score>
    var status: String = "pending", // pending (cả 2 chưa có điểm), active (1/2 có điểm), finished (cả 2 có điểm)
    var winnerId: String? = null,
    @ServerTimestamp val createdAt: Date? = null
)
