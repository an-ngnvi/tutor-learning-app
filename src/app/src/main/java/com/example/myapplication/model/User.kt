package com.example.myapplication.model

import com.google.firebase.firestore.PropertyName

data class User(
    @get:PropertyName("userId") @set:PropertyName("userId") var uid: String = "",
    var name: String = "",
    var avatarBase64: String? = null,
    var coverBase64: String? = null,
    var certificationBase64: String? = null,
    @get:PropertyName("role") @set:PropertyName("role") var role: String = "",
    var email: String = "",
    var status: String = "",
    var bio: String = "Sống là để cống hiến",
    var friends: List<String> = emptyList(),
    var friendRequests: List<String> = emptyList(),
    var followers: List<String> = emptyList(),
    var coins: Long = 0,
    var followerCount: Int = 0,
    var followingCount: Int = 0,
    var streakCount: Int = 0,
    var lastStudyDate: Long = 0,
    val unlockedAchievements: List<String> = listOf(),
    val achievementProgress: Map<String, Int> = mapOf()
)
