package com.example.myapplication.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class DubbingPost(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val videoId: String = "",
    val videoTitle: String = "", 
    val thumbnailUrl: String = "", 
    val audioUrl: String = "",
    val timestamp: Timestamp? = null,
    val votes: List<String> = listOf(),
    val voteCount: Int = 0,
    val commentCount: Int = 0
)
