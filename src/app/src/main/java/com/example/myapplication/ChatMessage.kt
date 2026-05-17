package com.example.myapplication

/**
 * Đại diện cho một tin nhắn trong cuộc hội thoại.
 * @param text Nội dung tin nhắn.
 * @param sender Ai là người gửi tin nhắn.
 * @param timestamp Thời gian gửi.
 */
data class ChatMessage(
    val text: String,
    val sender: Sender,
    val timestamp: Long = System.currentTimeMillis()
) {
    enum class Sender {
        USER, AI
    }
}
