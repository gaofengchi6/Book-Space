package com.example.myapplication

import android.app.DownloadManager
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import com.example.myapplication.models.Book
import com.example.myapplication.models.Chapter


class BookViewModel() : ViewModel() {
    var books by mutableStateOf<List<Book>>(emptyList())
    var currentBook by mutableStateOf<Book?>(null)
    var currentChapter by mutableStateOf<Chapter?>(null)

    // Stores the date since the book was last accessed
    var lastAccessed by mutableStateOf("")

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
                lastAccessed = lastAccessed,
                chapters = sampleChapters,
                totalPages = 120,
                currentPage = 1
            ),
            Book(
                id = "2",
                title = "Book 2",
                author = "Author 2",
                coverImageUrl = "url",
                lastAccessed = lastAccessed,
                chapters = sampleChapters,
                totalPages = 120,
                currentPage = 1
            ),
            Book(
                id = "3",
                title = "Book 3",
                author = "Author 3",
                coverImageUrl = "url",
                lastAccessed = lastAccessed,
                chapters = sampleChapters,
                totalPages = 120,
                currentPage = 1
            ),
        )

        currentBook = Book(
            id = "2",
            title = "Book 2",
            author = "Author 2",
            coverImageUrl = "url",
            lastAccessed = lastAccessed,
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


    // add book
    fun addBook(book: Book) {
        books += book
    }

    // download book
    fun downloadBook(context: Context, url: String) {
        // https://developer.android.com/reference/android/app/DownloadManager.Request#setDestinationInExternalFilesDir(android.content.Context,%20java.lang.String,%20java.lang.String)
        // https://developer.android.com/reference/android/app/DownloadManager
        //
        try {
            var link = url.toUri()
            val request = DownloadManager.Request(link)
            // once we decided where to store book, uncomment below
            //    .setDestinationInExternalFilesDir( context, String dirType, String subPath)

            val downloadManager =
                context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

            // download
            val downloadResult = downloadManager.enqueue(request)

            //create book, parameters are tempo
            val newBook = Book(
                id = downloadResult.toString(),
                title = "placeholder",
                author = "placeholder",
                coverImageUrl = "placeholder",
                lastAccessed = "placeholder",
                chapters = emptyList(),
                totalPages = 0,
                currentPage = 0
            )

            // add to library
            addBook(newBook)

        } catch (e: Exception) {
            // failure message or something
        }
    }

    // search word inside book
    fun searchWordBook(book: Book?, query: String): List<Chapter> {
        if (book == null || query.isBlank()) return emptyList()

        return book.chapters.filter { chapter ->
            chapter.title.contains(query, ignoreCase = true) || chapter.content.contains(query, ignoreCase = true)
        }
    }

}




