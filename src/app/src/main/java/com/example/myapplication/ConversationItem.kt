package com.example.myapplication

data class ConversationItem(
    val initialLine: String,
    val options: List<String>,
    val correctOptionIndex: Int
)