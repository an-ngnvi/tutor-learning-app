package com.example.myapplication.model

import com.google.firebase.Timestamp

data class Post(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userAvatar: String? = null,
    val content: String = "",
    val imageUrl: String? = null,
    val timestamp: Timestamp? = null,
    val likeCount: Int = 0,
    val commentCount: Int = 0,
    val likedBy: List<String> = listOf()
)
