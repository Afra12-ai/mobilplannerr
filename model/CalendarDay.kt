package com.example.mobileplaner.model

import java.util.Date

data class CalendarDay(
    val date: Date,
    val dayName: String,
    val dayNumber: String,
    var isSelected: Boolean = false
)