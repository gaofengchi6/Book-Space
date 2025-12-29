package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Insert
    suspend fun insertBook(book: Book): Long

    @Query("SELECT * FROM book WHERE title = :title")
    fun findBook(title: String): Flow<List<Book>>

    @Query("DELETE FROM book WHERE title = :title")
    suspend fun deleteBook(title: String)

    @Query("SELECT * FROM book")
    fun getAllBooks(): Flow<List<Book>>

    @Query("SELECT * FROM book")
    suspend fun getAllBooksOnce(): List<Book>

    @Query("UPDATE book SET lastAccessed = :lastAccesed WHERE bookId = :id")
    suspend fun updateLastAccessed(id: Long, lastAccesed: String)
}