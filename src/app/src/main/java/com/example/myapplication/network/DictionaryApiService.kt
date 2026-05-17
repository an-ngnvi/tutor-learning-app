package com.example.myapplication.network

import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Defines the API endpoints for the Free Dictionary API.
 * Retrofit will create an implementation of this interface.
 */
interface DictionaryApiService {

    /**
     * Fetches the definition and other information for a given word.
     * The URL will be appended to the base URL.
     * Example: "https://api.dictionaryapi.dev/api/v2/entries/en/hello"
     */
    @GET("entries/en/{word}")
    suspend fun getWordInfo(@Path("word") word: String): List<WordInfo>
}
