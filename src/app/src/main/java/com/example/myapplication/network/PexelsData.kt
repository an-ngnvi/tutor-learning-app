package com.example.myapplication.network

import com.google.gson.annotations.SerializedName

data class PexelsResponse(
    val photos: List<PexelsPhoto>
)

data class PexelsPhoto(
    val src: PexelsPhotoSource
)

data class PexelsPhotoSource(
    @SerializedName("medium") val mediumUrl: String
)
