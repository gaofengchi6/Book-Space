package com.example.myapplication.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ChapterRepository @Inject constructor(
    private val chapterDao: ChapterDao
) {
    fun allChaptersForBook(bookId: Int): Flow<List<Chapter>>{
        return chapterDao.findChaptersForBook(bookId)
    }

    fun findChapter(chapterId: Int): Flow<List<Chapter>>{
        return chapterDao.findChapter(chapterId)
    }

    suspend fun insertChapter(chapter: Chapter){
        return chapterDao.insertChapter(chapter)
    }
}