package com.example.myapplication

/**
 * Đại diện cho một câu hỏi ngữ pháp trắc nghiệm.
 * @param question Nội dung câu hỏi, có thể chứa chỗ trống "___" để điền.
 * @param options Danh sách các lựa chọn.
 * @param correctAnswer Đáp án đúng trong danh sách lựa chọn.
 */
data class GrammarQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswer: String
)
