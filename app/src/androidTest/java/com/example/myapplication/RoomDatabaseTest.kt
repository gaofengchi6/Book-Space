package com.example.myapplication
import com.example.myapplication.data.AppRoomDatabase
import com.example.myapplication.data.Book
import com.example.myapplication.data.BookDao
import com.example.myapplication.data.Chapter
import com.example.myapplication.data.ChapterDao
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class RoomDatabaseTest {
    private lateinit var bookDao: BookDao
    private lateinit var chapterDao: ChapterDao
    private lateinit var appRoomDatabase: AppRoomDatabase

    private val book1 = Book("BOOK #1", "MAHEK PATEL", "BOOK COVER PATH", "2025-11-05", "STORAGE BOOK", "MAHEK PATEL")
    private val book2 = Book("BOOK #2", "MAHEK PATEL","BOOK COVER PATH", "2025-11-05", "STORAGE BOOK", "MAHEK PATEL")
    private val chapter1 = Chapter(1, "CHAPTER 1", "FIRST CHAPTER", 0, 0)
    private val chapter2 = Chapter(1, "CHAPTER 2", "SECOND CHAPTER", 0, 0)

    @Before
    fun createDb(){
        val context: Context = ApplicationProvider.getApplicationContext()
        appRoomDatabase = Room.inMemoryDatabaseBuilder(context, AppRoomDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        bookDao = appRoomDatabase.bookDao()
        chapterDao = appRoomDatabase.chapterDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb(){
        appRoomDatabase.close()
    }

    @Test
    @Throws(Exception::class)
    fun daoCreate_createBook() = runBlocking {
        val book = Book("BOOK #1", "MAHEK PATEL", "BOOK COVER PATH", "2025-11-05", "STORAGE BOOK", "MAHEK PATEL")
        assertEquals("BOOK #1", book.title)
        assertEquals("MAHEK PATEL", book.authorName)
    }

    @Test
    @Throws(Exception::class)
    fun daoInsert_insertsBookIntoDB() = runBlocking {
        addBooksToDb()
        val allBooks = bookDao.getAllBooks().first()
        val expected1 = allBooks[0]
        val expected2 = allBooks[1]
        assertEquals(book1.title, expected1.title)
        assertEquals(book2.title, expected2.title)
    }

    @Test
    @Throws(Exception::class)
    fun daoReturn_returnsAllBookIntoDB() = runBlocking {
        addBooksToDb()
        val allBooks = bookDao.getAllBooks().first()
        val expected1 = allBooks[0]
        val expected2 = allBooks[1]
        assertEquals(book1.title, expected1.title)
        assertEquals(book2.title, expected2.title)
    }

    @Test
    @Throws(Exception::class)
    fun daoReturn_returnsAllBookIdIntoDB() = runBlocking {
        val id1 = addABookToDb(book1)
        val id2 = addABookToDb(book2)
        val allBooks = bookDao.getAllBooks().first()
        assertEquals(id1, allBooks[0].bookId)
        assertEquals(id2, allBooks[1].bookId)
    }

    @Test
    @Throws(Exception::class)
    fun daoInsert_insertsBooksToDB() = runBlocking {
        addABookToDb(book1)
        addAChapterToDB(chapter1)
        addAChapterToDB(chapter2)
        val allChapters = chapterDao.findChaptersForBook(1).first()
        assertEquals(chapter1.chapterName, allChapters[0].chapterName)
        assertEquals(chapter2.chapterName, allChapters[1].chapterName)
    }

    @Test
    @Throws(Exception::class)
    fun daoReturn_returnsAllBooksToDB() = runBlocking {
        addABookToDb(book1)
        addAChapterToDB(chapter1)
        addAChapterToDB(chapter2)
        val allChapters = chapterDao.findChaptersForBook(1).first()
        assertEquals(2, allChapters.size)
    }

    @Test
    @Throws(Exception::class)
    fun daoUpdate_updateLastPosition() = runBlocking {
        addABookToDb(book1)
        addAChapterToDB(chapter1)
        addAChapterToDB(chapter2)

        val insertedChapter = chapterDao.findChaptersForBook(1).first().first{
            it.chapterName == "CHAPTER 1"
        }
        updateLastPosition(insertedChapter.chapterId)

        val updatedChapter = chapterDao.findChaptersForBook(1).first().first{
            it.chapterName == "CHAPTER 1"
        }
        assertEquals(10, updatedChapter.lastAccessedLocation)
    }

    private suspend fun addABookToDb(book: Book): Long{
        return bookDao.insertBook(book)
    }

    private suspend fun addBooksToDb(){
        bookDao.insertBook(book1)
        bookDao.insertBook(book2)
    }

    private suspend fun addAChapterToDB(chapter: Chapter){
        chapterDao.insertChapter(chapter)
    }

    private suspend fun updateLastPosition(chapterId: Long){
        chapterDao.updateLastAccessedLocation(chapterId, 10)
    }
}