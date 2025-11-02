package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChapterDao {
    @Insert
    suspend fun insertChapter(chapter: Chapter)

    @Query("SELECT * FROM chapter WHERE bookId = :bookId")
    fun findChaptersForBook(bookId: Int):Flow<List<Chapter>>

    @Query("SELECT * FROM chapter WHERE chapterId = :chapterId")
    fun findChapter(chapterId: Int):Flow<List<Chapter>>

//    @Query("SELECT * FROM chapter WHERE chapterId = :chapterId")
//    fun deleteChapter(chapterId: Int)
}