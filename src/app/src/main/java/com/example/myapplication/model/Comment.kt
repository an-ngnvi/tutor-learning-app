package com.example.myapplication.model

import com.google.firebase.Timestamp

data class Comment(
    val id: String = "",
    val postId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userAvatar: String? = null,
    val content: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val isTutor: Boolean = false
)