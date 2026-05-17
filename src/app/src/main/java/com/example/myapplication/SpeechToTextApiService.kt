package com.example.myapplication

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

// Interface for Google Speech-to-Text API
interface SpeechToTextApiService {
    @POST("v1/speech:recognize")
    suspend fun recognize(
        @Query("key") apiKey: String,
        @Body body: RecognitionRequest
    ): RecognitionResponse
}
