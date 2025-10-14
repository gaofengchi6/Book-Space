package com.example.myapplication

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import com.example.myapplication.models.Book
import com.example.myapplication.models.Chapter

class BookViewModel() : ViewModel(){
    var books by mutableStateOf<List<Book>>(emptyList())
    var currentBook by mutableStateOf<Book?>(null)
    var currentChapter by mutableStateOf<Chapter?>(null)

    init {
        loadMockBooks()
    }

    private fun loadMockBooks() {
        val sampleChapters = listOf(
            Chapter("1", "Chapter 1: The Beginning", "This is the first sample chapter.", 1),
            Chapter("2", "Chapter 2: The Journey", "This is the second sample chapter.", 2),
            Chapter("3", "Chapter 3: The End", "This is the last sample chapter.", 3)
        )
        books = listOf(
            Book(
                id = "1",
                title = "Book 1",
                author = "Author 1",
                coverImageUrl = "url",
                lastAccessed = "2025-10-12",
                chapters = sampleChapters,
                totalPages = 120,
                currentPage = 1
            ),
            Book(
                id = "2",
                title = "Book 2",
                author = "Author 2",
                coverImageUrl = "url",
                lastAccessed = "2025-10-12",
                chapters = sampleChapters,
                totalPages = 120,
                currentPage = 1
            )

        )
        currentBook = Book(
            id = "2",
            title = "Book 2",
            author = "Author 2",
            coverImageUrl = "url",
            lastAccessed = "2025-10-12",
            chapters = sampleChapters,
            totalPages = 120,
            currentPage = 1
        )

    }
    fun selectBook(book: Book) {
        currentBook = book
    }

    fun selectChapter(chapter: Chapter) {
        currentChapter = chapter
    }

}