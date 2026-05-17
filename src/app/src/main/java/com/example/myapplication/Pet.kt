package com.example.myapplication

data class Pet(
    val userId: String = "",
    val name: String = "Thú cưng",
    val type: String = "cat", // Mặc định là 'cat', loại mới sẽ là 'bo'
    var hunger: Int = 80,
    var happiness: Int = 70,
    var level: Int = 1,
    var exp: Int = 0,
    val lastFed: Long = System.currentTimeMillis(),
    val lastPlayed: Long = System.currentTimeMillis()
)
