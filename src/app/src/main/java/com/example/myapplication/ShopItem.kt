package com.example.myapplication

data class ShopItem(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Int = 0,
    val imageUrl: String = "",
    val type: String = "item" // Mặc định là 'item', pet sẽ là 'pet'
)
