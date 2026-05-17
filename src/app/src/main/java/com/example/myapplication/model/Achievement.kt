package com.example.myapplication.model

import androidx.annotation.DrawableRes

enum class AchievementMetric {
    TOPICS_COMPLETED,
    WINS,
    STREAK,
    // Add other metrics as needed
}

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    @DrawableRes val iconRes: Int,
    val metric: AchievementMetric,
    val targetValue: Int
)
