package com.example.myapplication.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class ChapterRepository @Inject constructor(
    private val chapterDao: ChapterDao
) {
    /***
     * @param bookId
     * @return Flow<List<Chapter>>
     * Returns a flow list of chapters with the corresponding BOOK ID
     */
    fun allChaptersForBook(bookId: Long): Flow<List<Chapter>>{
        return chapterDao.findChaptersForBook(bookId)
    }

    // for search
    suspend fun getChaptersForBookOnce(bookId: Long): List<Chapter> {
        return chapterDao.findChaptersForBook(bookId).first()
    }

    /***
     * @param chapter
     * Inserts a chapter into the DB
     */
    suspend fun insertChapter(chapter: Chapter){
        return chapterDao.insertChapter(chapter)
    }

    /***
     * @param chapterId
     * @param scrollY
     * Update the last position of the chapter with the new scrollY value
     */
    suspend fun updateLastAccessedLocation(chapterId: Long, scrollY: Int){
        return chapterDao.updateLastAccessedLocation(chapterId, scrollY)
    }

    /***
     * @param chapterId
     * @param index
     * Stores the last sentence read
     */
    suspend fun updateLastReadSentence(chapterId: Long, index: Int){
        return chapterDao.updateLastReadSentence(chapterId, index)
    }
//    fun findChapter(chapterId: Long): Flow<List<Chapter>>{
//        return chapterDao.findChapter(chapterId)
//    }
}