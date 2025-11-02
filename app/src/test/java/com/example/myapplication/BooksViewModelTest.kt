package com.example.myapplication

import com.example.myapplication.models.Book
import com.example.myapplication.models.Chapter
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
class BooksViewModelTest {
    private lateinit var viewModel: BookViewModel
    private lateinit var sampleBook: Book
    private lateinit var sampleChapter: Chapter
    @Before
    fun setup() {
        viewModel = BookViewModel()

        sampleChapter = Chapter(
            id = "1",
            title = "Sample Chapter",
            content = "Sample text content",
            pageNumber = 1
        )
        sampleBook = Book(
            id = "1",
            title = "Sample Book",
            author = "Author",
            coverImageUrl = "url",
            lastAccessed = "2025-10-16",
            chapters = listOf(sampleChapter),
            totalPages = 200,
            currentPage = 5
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
            id = "4",
            title = "New Book",
            author = "New Author",
            coverImageUrl = "new url",
            lastAccessed = "2025-10-12",
            chapters = listOf(sampleChapter),
            totalPages = 200,
            currentPage = 5
        )
        viewModel.addBook(newBook)
        assertEquals(4, viewModel.books.size)
    }
}

