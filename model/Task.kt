package com.example.mobileplaner.model

data class Task(
    val id: Int = 0,
    val title: String,
    val timeRange: String,
    var isComplated: Boolean
)