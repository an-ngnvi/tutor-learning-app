package com.example.myapplication

data class Plant(
    val userId: String = "",
    var level: Int = 0,
    var totalExperience: Long = 0, // Changed to Long to store total XP
    var lastUpdated: Long = 0
)
