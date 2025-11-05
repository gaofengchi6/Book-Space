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


    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockBookRepository = mockk(relaxed = true)
        mockChapterRepository = mockk(relaxed = true)
        mockContext = mockk(relaxed = true)
        every { mockBookRepository.allBooks } returns MutableStateFlow(emptyList())
                
        viewModel = BookViewModel(mockBookRepository, mockChapterRepository, mockContext)


        sampleChapter = Chapter(
            bookId = 1,
            chapterName = "Sample Chapter",
            chapterContent = "Sample text content",
            lastAccessedLocation = 0
        )
        sampleBook = Book(
            title = "Sample Book",
            authorName = "Author",
            bookCover = "url",
            lastAccessed = "2025-10-16",
            storageURL = "/extracted",
            sourceURL = "link"
        )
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

    @Test
    fun addBookToDBTest() = runTest {
        val newBook = Book(
            title = "New Book",
            authorName = sampleBook.authorName,
            bookCover = sampleBook.bookCover,
            lastAccessed = sampleBook.lastAccessed,
            storageURL = sampleBook.storageURL,
            sourceURL = sampleBook.sourceURL
        )

        val chapters = listOf(sampleChapter)

        coEvery { mockBookRepository.insertBook(any()) } returns 1L
        coEvery { mockChapterRepository.insertChapter(any()) } just Runs

        viewModel.addBook(newBook, chapters)

        coVerify { mockBookRepository.insertBook(newBook) }
        coVerify(exactly = chapters.size) { mockChapterRepository.insertChapter(any()) }
    }

    @Test
    fun addChapterToDBTest() = runTest {
        coEvery { mockChapterRepository.insertChapter(any()) } just Runs

        viewModel.addChapter(sampleChapter)

        coVerify { mockChapterRepository.insertChapter(sampleChapter) }
    }


}

