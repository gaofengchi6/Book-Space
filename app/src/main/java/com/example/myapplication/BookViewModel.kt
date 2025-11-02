package com.example.myapplication

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.BookRepository
import com.example.myapplication.data.ChapterRepository
//import com.example.myapplication.models.Book
//import com.example.myapplication.models.Chapter
import com.example.myapplication.utility.BookDownloadRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import com.example.myapplication.data.Book
import com.example.myapplication.data.Chapter

@HiltViewModel
class BookViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val chapterRepository: ChapterRepository
) : ViewModel() {

    private val _allBooks = MutableStateFlow<List<Book>>(emptyList())
    val allBooks: StateFlow<List<Book>> = _allBooks.asStateFlow()

//    var books by mutableStateOf<List<Book>>(emptyList())
    var currentBook by mutableStateOf<Book?>(null)
    var currentChapter by mutableStateOf<Chapter?>(null)

    // Stores the date since the book was last accessed
    // var lastAccessed by mutableStateOf("")

    // create an instance of bookdownloadrepository
    lateinit var bookDownloadRepo: BookDownloadRepository

    init {
        viewModelScope.launch {
            bookRepository.allBooks.collect{
                books -> _allBooks.value = books
            }
        }
    }

    fun selectBook(book: Book) {
        currentBook = book
    }

    fun selectChapter(chapter: Chapter) {
        currentChapter = chapter
    }


    // add book
    fun addBook(book: Book) {
        viewModelScope.launch {
            bookRepository.insertBook(book)
        }
    }

    // have a status message to handle error
    var statusForDownload by mutableStateOf("")

    // download book in an async way
    fun downloadBook(url: String, name: String) {
        viewModelScope.launch {
            try {
                val checkSuccess = withContext(Dispatchers.IO) {
                    bookDownloadRepo.downloadAndProcessBook(url, name)
                }
                if (checkSuccess) {
//                    val newBook = Book(
//                        id = name,
//                        title = name,
//                        author = "Author",
//                        coverImageUrl = "placeholder",
//                        lastAccessed = System.currentTimeMillis().toString(),
//                        chapters = emptyList(),
//                    )
                    bookDownloadRepo.downloadAndProcessBook(url, name) {
                        parsedBook -> addBook(parsedBook)
                    }
                    statusForDownload = "Download and parsing complete!"
                } else {
                    statusForDownload = "Download or parsing failed."
                }
            } catch (e: Exception) {
                e.printStackTrace()
                statusForDownload = "An error occurred while downloading '$name'."
            }
        }
    }


    // search word inside book
//    fun searchWordBook(book: Book?, query: String): List<Chapter> {
//        if (book == null || query.isBlank()) return emptyList()
//
//        return book.chapters.filter { chapter ->
//            chapter.title.contains(query, ignoreCase = true) || chapter.content.contains(query, ignoreCase = true)
//        }
//    }

    // initialized the repo for downloading book
    fun initBookRepository(context: Context) {
        if (!::bookDownloadRepo.isInitialized) {
            bookDownloadRepo = BookDownloadRepository(context)
        }
    }




}




