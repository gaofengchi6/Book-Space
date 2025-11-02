package com.example.myapplication

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapplication.models.Book
import com.example.myapplication.models.Chapter
import com.example.myapplication.utility.BookDownloadRepository
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BookViewModel() : ViewModel() {
    var books by mutableStateOf<List<Book>>(emptyList())
    var currentBook by mutableStateOf<Book?>(null)
    var currentChapter by mutableStateOf<Chapter?>(null)

    // Stores the date since the book was last accessed
    // var lastAccessed by mutableStateOf("")

    // create an instance of bookdownloadrepository
    lateinit var bookDownloadRepo: BookDownloadRepository

    init {
        loadMockBooks()
    }

    fun loadMockBooks() {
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
                lastAccessed = "2025-10-16",
                chapters = sampleChapters,
                totalPages = 120,
                currentPage = 1
            ),
            Book(
                id = "2",
                title = "Book 2",
                author = "Author 2",
                coverImageUrl = "url",
                lastAccessed = "2025-10-16",
                chapters = sampleChapters,
                totalPages = 120,
                currentPage = 1
            ),
            Book(
                id = "3",
                title = "Book 3",
                author = "Author 3",
                coverImageUrl = "url",
                lastAccessed = "2025-10-16",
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
            lastAccessed = "2025-10-16",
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

    // Parsing progress indicators
    var parsingProgress by mutableStateOf("")
    var parsingPercentage by mutableIntStateOf(0)
    var isParsing by mutableStateOf(false)

    // have a status message to handle error
    var statusForDownload by mutableStateOf("")

    // download book in an async way
    fun downloadBook(url: String, bookName: String) {
        viewModelScope.launch {
            try {
                statusForDownload = "Starting download..."  // To be added to string resources
                isParsing = true
                parsingProgress = "Initializing..."
                parsingPercentage = 0


                val success = withContext(Dispatchers.IO) {
                    bookDownloadRepo.downloadAndProcessBook(url, bookName)
                }

                statusForDownload = if (success) {
                    "Book downloaded and processed successfully!"
                } else {
                    "Failed to download and process book"
                }

            } catch (e: Exception) {
                statusForDownload = "Error: ${e.message}"
            } finally {
                isParsing = false
                parsingProgress = ""
                parsingPercentage = 0
            }
        }
    }



    // search word inside book
    fun searchWordBook(book: Book?, query: String): List<Chapter> {
        if (book == null || query.isBlank()) return emptyList()

        return book.chapters.filter { chapter ->
            chapter.title.contains(query, ignoreCase = true) || chapter.content.contains(query, ignoreCase = true)
        }
    }

    // initialized the repo for downloading book
    fun initBookRepository(context: Context) {
        if (!::bookDownloadRepo.isInitialized) {
            bookDownloadRepo = BookDownloadRepository(context)
            bookDownloadRepo.setProgressCallback { message, percent ->
                updateParsingProgress(message, percent)
            }
        }
    }
    fun updateParsingProgress(message: String, percent: Int = 0) {
        parsingProgress = message
        parsingPercentage = percent
    }

    fun clearStatus() {
        statusForDownload = ""
        parsingProgress = ""
        parsingPercentage = 0
        isParsing = false
    }




}




