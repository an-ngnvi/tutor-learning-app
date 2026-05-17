package com.example.myapplication.network

// Request tổng
data class GeminiRequest(
    val contents: List<Content>
)

// Nội dung (User hoặc Model)
data class Content(
    val role: String = "user",
    val parts: List<Part>
)

// Một phần nội dung (có thể là Text hoặc Ảnh)
data class Part(
    val text: String? = null,
    val inlineData: InlineData? = null
)

// Dữ liệu ảnh (Base64)
data class InlineData(
    val mimeType: String, // Ví dụ: "image/jpeg"
    val data: String      // Chuỗi Base64 của ảnh
)

// Response trả về
data class GeminiResponse(
    val candidates: List<Candidate>?
)

data class Candidate(
    val content: Content?
)

// Parsed from response text (for Reflex Practice) - Kept from old version
data class GeminiEvaluation(
    val score: Int,
    val feedback: String
)
