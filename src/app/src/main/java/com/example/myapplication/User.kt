package com.example.myapplication

import com.google.firebase.firestore.IgnoreExtraProperties

// Use @IgnoreExtraProperties to avoid crashes if new fields are added to Firestore documents
@IgnoreExtraProperties
data class User(
    var id: String = "",       // User's unique ID from Firebase Auth
    val name: String = "",     // User's display name
    val email: String = "",    // User's email
    val coins: Long = 0,     // Number of coins
    val wins: Long = 0,      // Total wins
    val losses: Long = 0,    // Total losses
    val points: Long = 0,     // Total points for leaderboard ranking
    val friends: List<String> = emptyList(), // List of friend IDs
    val friendRequests: List<String> = emptyList(), // List of IDs of users who sent friend requests
    val avatarBase64: String = "", // Base64 string of avatar image
    val dailyAiScore: Long = 0, // Score for the daily AI competition
    val lastAiScoreDate: Long = 0, // Timestamp of the last AI score update
    val previousDayScore: Long = 0, // Score of the previous day (for rewards)
    val previousDayDate: Long = 0, // Timestamp of the previous day
    val lastRewardClaimDate: Long = 0, // Timestamp of the last daily reward claim
    val dailyAiPlays: Int = 0, // Number of times user played AI arena today
    val lastAiPlayDate: Long = 0, // Date of the last AI arena play
    val totalAiMatches: Long = 0 // Total number of AI matches played
)
