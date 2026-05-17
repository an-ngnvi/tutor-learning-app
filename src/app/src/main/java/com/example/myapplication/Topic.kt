package com.example.myapplication

// Unified Topic data class
data class Topic(
    val topic_id: String? = null, 
    val name: String, 
    val levels: List<ConversationLevel>? = null, 
    var isLocked: Boolean = true
)
