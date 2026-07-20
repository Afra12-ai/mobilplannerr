package com.example.mobileplaner.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TodoDao {
    @Query("SELECT * FROM Todo_table WHERE date = :selectedDate ORDER BY id DESC")
    suspend fun getTodosByDate(selectedDate: String): List<Todo_table>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodo(todo: Todo_table)

    @Delete
    suspend fun deleteTodo(todo: Todo_table)

    @Query("UPDATE Todo_table SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateCompletion(id: Int, isCompleted: Boolean)
}