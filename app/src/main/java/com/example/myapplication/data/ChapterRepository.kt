package com.example.myapplication.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ChapterRepository @Inject constructor(
    private val chapterDao: ChapterDao
) {
    fun allChaptersForBook(bookId: Long): Flow<List<Chapter>>{
        return chapterDao.findChaptersForBook(bookId)
    }

    fun findChapter(chapterId: Long): Flow<List<Chapter>>{
        return chapterDao.findChapter(chapterId)
    }

    suspend fun insertChapter(chapter: Chapter){
        return chapterDao.insertChapter(chapter)
    }

    suspend fun updateLastAccessedLocation(chapterId: Long, scrollY: Int){
        return chapterDao.updateLastAccessedLocation(chapterId, scrollY)
    }
}