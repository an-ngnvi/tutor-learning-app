package com.example.myapplication.network

import com.google.gson.annotations.SerializedName

data class PixabayResponse(
    val total: Int,
    val totalHits: Int,
    @SerializedName("hits")
    val hits: List<PixabayImage>
)

data class PixabayImage(
    val id: Int,
    @SerializedName("webformatURL")
    val webformatURL: String, // URL ảnh chất lượng trung bình, phù hợp hiển thị trên mobile
    @SerializedName("largeImageURL")
    val largeImageURL: String,
    val tags: String
)
