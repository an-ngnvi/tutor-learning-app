package com.example.myapplication.network

import retrofit2.http.GET
import retrofit2.http.Query

interface PixabayApiService {
    @GET("api/")
    suspend fun searchImages(
        @Query("key") apiKey: String,
        @Query("q") query: String,
        @Query("image_type") imageType: String = "illustration", // Default to cartoon/illustration
        @Query("per_page") perPage: Int = 3
    ): PixabayResponse
}
