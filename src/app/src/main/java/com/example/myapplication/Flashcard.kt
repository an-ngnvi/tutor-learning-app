package com.example.myapplication

import androidx.annotation.DrawableRes

data class Flashcard(
    val word: String,
    val phonetic: String,
    val meaning: String,
    @DrawableRes val imageResId: Int,
    var isFavorite: Boolean = false
)
