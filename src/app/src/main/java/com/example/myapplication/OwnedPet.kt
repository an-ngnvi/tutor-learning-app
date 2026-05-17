package com.example.myapplication

data class OwnedPet(
    val id: String = "",
    val name: String = "",
    val type: String = "cat",
    val imageUrl: String = "",
    val description: String = "" // Thêm trường mô tả
)
