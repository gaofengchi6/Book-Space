package com.example.myapplication

import com.example.myapplication.data.Book
import com.example.myapplication.data.BookRepository
import com.example.myapplication.data.Chapter
import com.example.myapplication.data.ChapterRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
class BooksViewModelTest {
    private lateinit var viewModel: BookViewModel
    private lateinit var mockBookRepository: BookRepository
    private lateinit var mockChapterRepository: ChapterRepository
    private lateinit var sampleBook: Book
    private lateinit var sampleChapter: Chapter


    @Before
    fun setup() {
        mockBookRepository = mockk(relaxed = true)
        mockChapterRepository = mockk(relaxed = true)
        every { mockBookRepository.allBooks } returns MutableStateFlow(emptyList())
                
        viewModel = BookViewModel(mockBookRepository, mockChapterRepository)

        sampleChapter = Chapter(
            bookId = 1,
            chapterName = "Sample Chapter",
            chapterContent = "Sample text content",
        )
        sampleBook = Book(
            title = "Sample Book",
            authorName = "Author",
            bookCover = "url",
            lastAccessed = "2025-10-16"
        )
    }
    @Test
    fun selectBookShouldSetCurrentBookCorrectly() {
        viewModel.selectBook(sampleBook)
        assertEquals(sampleBook, viewModel.currentBook)
    }
    @Test
    fun selectChapterShouldSetCurrentChapterCorrectly() {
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
        )
        viewModel.addBook(newBook)
    }
}

