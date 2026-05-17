package com.example.myapplication

import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File

class GoogleSpeechToTextService {

    companion object {
        private const val TAG = "SpeechToTextService"
        // IMPORTANT: Replace with your actual API key and move to a secure location
        private const val API_KEY = "AIzaSyApn5ACnrO2R6ZGVLu7df_Xhg2OmyoVLuM"
        private const val BASE_URL = "https://speech.googleapis.com/"
    }

    private val apiService: SpeechToTextApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SpeechToTextApiService::class.java)
    }

    suspend fun transcribeAudio(file: File): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Attempting to transcribe audio file: ${file.absolutePath}")
                if (!file.exists()) {
                    return@withContext Result.failure(Exception("File does not exist"))
                }
                
                val audioBytes = file.readBytes()
                if (audioBytes.isEmpty()) {
                    return@withContext Result.failure(Exception("Audio file is empty"))
                }
                
                val encodedAudio = Base64.encodeToString(audioBytes, Base64.NO_WRAP)
                Log.d(TAG, "Audio file size: ${audioBytes.size} bytes")

                val request = RecognitionRequest(
                    config = RecognitionConfig(
                        encoding = "AMR_WB",
                        sampleRateHertz = 16000,
                        languageCode = "en-US"
                    ),
                    audio = RecognitionAudio(
                        content = encodedAudio
                    )
                )

                val response = apiService.recognize(API_KEY, request)
                val transcript = response.results?.firstOrNull()?.alternatives?.firstOrNull()?.transcript
                
                if (!transcript.isNullOrEmpty()) {
                    Log.d(TAG, "Successfully transcribed: $transcript")
                    Result.success(transcript)
                } else {
                     Log.w(TAG, "No transcript returned. Response: $response")
                    Result.failure(Exception("No speech recognized (Audio unclear or silence)"))
                }
            } catch (e: HttpException) {
                val errorCode = e.code()
                val errorBody = e.response()?.errorBody()?.string()
                Log.e(TAG, "API call failed: $errorCode - $errorBody")
                Result.failure(Exception("API Error $errorCode: $errorBody"))
            } catch (e: Exception) {
                Log.e(TAG, "Transcription failed", e)
                Result.failure(e)
            }
        }
    }
}
