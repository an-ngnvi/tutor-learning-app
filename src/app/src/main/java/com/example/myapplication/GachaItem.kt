package com.example.myapplication

import androidx.annotation.DrawableRes

enum class Rarity(val color: String) {
    COMMON("#9E9E9E"),
    RARE("#42A5F5"),
    EPIC("#AB47BC"),
    LEGENDARY("#FFA000")
}

data class GachaItem(
    val name: String,
    val rarity: Rarity,
    @DrawableRes val imageResId: Int
)
