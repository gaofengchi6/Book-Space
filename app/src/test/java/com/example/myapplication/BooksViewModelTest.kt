package com.example.myapplication

import android.content.Context
import com.example.myapplication.data.Book
import com.example.myapplication.data.BookRepository
import com.example.myapplication.data.Chapter
import com.example.myapplication.data.ChapterRepository
import io.mockk.every
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import org.junit.After


@OptIn(ExperimentalCoroutinesApi::class)
class BooksViewModelTest {
    private lateinit var viewModel: BookViewModel
    private lateinit var mockBookRepository: BookRepository
    private lateinit var mockChapterRepository: ChapterRepository
    private lateinit var mockContext: Context

    private lateinit var sampleBook: Book
    private lateinit var sampleChapter: Chapter

    private val testDispatcher = StandardTestDispatcher()
    // run test


    @Before
    fun setup() {

        Dispatchers.setMain(testDispatcher)

        sampleChapter = Chapter(
            bookId = 1,
            chapterName = "Sample Chapter",
            chapterContent = "Sample text content",
            lastAccessedLocation = 0,
            lastSentenceRead = 0
        )
        sampleBook = Book(
            title = "Sample Book",
            authorName = "Author",
            bookCover = "url",
            lastAccessed = "2025-10-16",
            storageURL = "/extracted",
            sourceURL = "link"
        )


        mockBookRepository = mockk(relaxed = true)
        mockChapterRepository = mockk(relaxed = true)
        mockContext = mockk(relaxed = true)

        every { mockBookRepository.allBooks } returns MutableStateFlow(emptyList())
        coEvery { mockBookRepository.getAllBooksOnce() }  returns emptyList()
        coEvery { mockChapterRepository.updateLastAccessedLocation(any(), any()) } just Runs


        viewModel = BookViewModel(mockBookRepository, mockChapterRepository, mockContext)

    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun selectBookShouldSetCurrentBookCorrectly(){
        viewModel.selectBook(sampleBook)
        assertEquals(sampleBook, viewModel.currentBook)
    }

    @Test
    fun selectChapterShouldSetCurrentChapterCorrectly()  {
        viewModel.selectChapter(sampleChapter)
        assertEquals(sampleChapter, viewModel.currentChapter)
    }

    @Test
    fun addBookShouldAddANewBook() {
        val newBook = Book(
            title = "New Book",
            authorName = "New Author",
            bookCover = "new url",
            lastAccessed = "2025-10-12",
            storageURL = "/extracted",
            sourceURL = "link"
        )
        viewModel.addBook(newBook, listOf(sampleChapter))
    }

    @Test
    fun updateParsingProgressUpdateStatusTest() {
        viewModel.updateParsingProgress(50.toString())
        assertEquals(50.toString(), viewModel.parsingProgress)
    }

    @Test
    fun clearStatusShouldResetProgressTest() {
        viewModel.updateParsingProgress(80.toString())
        viewModel.clearStatus()
        assertEquals("", viewModel.parsingProgress)
    }

}

