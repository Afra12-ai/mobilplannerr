package com.example.mobileplaner.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Todo_table")
data class Todo_table(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val taskName: String,
    val timeRange: String = "",
    val isCompleted: Boolean = false
)