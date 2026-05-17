package com.example.myapplication.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val PIXABAY_BASE_URL = "https://pixabay.com/"
    private const val DICTIONARY_BASE_URL = "https://api.dictionaryapi.dev/api/v2/"
    private const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/"

    // Standard OkHttpClient for most services
    private val defaultHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    // Extended timeout for Gemini API
    private val geminiHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val pixabayApiService: PixabayApiService by lazy {
        Retrofit.Builder()
            .baseUrl(PIXABAY_BASE_URL)
            .client(defaultHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PixabayApiService::class.java)
    }

    val dictionaryApiService: DictionaryApiService by lazy {
        Retrofit.Builder()
            .baseUrl(DICTIONARY_BASE_URL)
            .client(defaultHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DictionaryApiService::class.java)
    }
    
    val geminiApiService: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(GEMINI_BASE_URL)
            .client(geminiHttpClient) // Using the client with extended timeout
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeminiApiService::class.java)
    }
}
