package com.example.myapplication.model

data class Course(
    var id: String = "",
    val tutorId: String = "",
    val title: String = "",
    val schedule: String = "",
    val description: String = "",
    val price: Long = 0,
    val imageUrl: String? = null,
    val studentIds: List<String> = emptyList()
)