package com.example.myapplication

/**
 * Lớp đại diện cho một câu hỏi trong bài kiểm tra.
 * Đây là một sealed class, nghĩa là nó chỉ có thể có một số loại con nhất định (trong trường hợp này là Từ vựng hoặc Ngữ pháp).
 */
sealed class QuizItem {
    data class Vocabulary(
        val englishWord: String,
        val options: List<String>,
        val correctAnswer: String
    ) : QuizItem()

    data class Grammar(
        val question: String,
        val options: List<String>,
        val correctAnswer: String
    ) : QuizItem()
}
