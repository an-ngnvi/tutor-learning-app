package com.example.myapplication.network

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface GeminiApiService {

    // 1. Hàm Chat & Giải bài tập (Giữ nguyên)
    @POST("v1beta/models/gemini-2.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse

    // 2. Hàm Tạo ảnh minh họa (ĐÃ SỬA LẠI ĐÚNG ENDPOINT)
    // Endpoint updated to v1beta as per the correct API specification.
    @POST("v1beta/models/imagen-4.0-ultra-generate-001:predict")
    suspend fun generateImage(
        @Query("key") apiKey: String,
        @Body request: ImageGenerationRequest
    ): ImageGenerationResponse
}

// --- Data Classes cho hàm tạo ảnh ---

// Request
data class ImageGenerationRequest(
    val instances: List<ImagePrompt>,
    val parameters: ImageParameters? = null
)

data class ImagePrompt(
    val prompt: String
)

data class ImageParameters(
    val sampleCount: Int = 1,
    val aspectRatio: String? = "1:1"
)

// Response
data class ImageGenerationResponse(
    val predictions: List<GeneratedImageBase64>?
)

data class GeneratedImageBase64(
    val bytesBase64Encoded: String,
    val mimeType: String?
)
