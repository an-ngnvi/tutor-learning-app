package com.example.myapplication

/**
 * Đại diện cho một mục từ vựng.
 * @param english Từ hoặc cụm từ bằng tiếng Anh.
 * @param vietnamese Nghĩa tiếng Việt tương ứng.
 * @param exampleSentence Một câu ví dụ (tùy chọn) để sử dụng trong ngữ cảnh giao tiếp.
 * @param exampleSentence_vi Bản dịch tiếng Việt của câu ví dụ.
 * @param localImagePath Đường dẫn đến file ảnh đã lưu trong bộ nhớ máy.
 */
data class VocabularyItem(
    val english: String,
    val vietnamese: String,
    val exampleSentence: String? = null,
    val exampleSentence_vi: String? = null,
    var localImagePath: String? = null // Thêm trường này
)
