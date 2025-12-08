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
    fun findChaptersForBook(bookId: Long):Flow<List<Chapter>>

    @Query("SELECT * FROM chapter WHERE bookId = :bookId")
    suspend fun getChaptersForBookOnce(bookId: Long): List<Chapter>

    @Query("UPDATE chapter SET lastAccessedLocation = :scrollY WHERE chapterId = :chapterId")
    suspend fun updateLastAccessedLocation(chapterId: Long, scrollY: Int)

    @Query("UPDATE chapter SET lastSentenceRead = :index WHERE chapterId = :chapterId")
    suspend fun updateLastReadSentence(chapterId: Long, index: Int)

//    @Query("SELECT * FROM chapter WHERE chapterId = :chapterId")
//    fun findChapter(chapterId: Long):Flow<List<Chapter>>

//    @Query("SELECT * FROM chapter WHERE chapterId = :chapterId")
//    fun deleteChapter(chapterId: Int)
}