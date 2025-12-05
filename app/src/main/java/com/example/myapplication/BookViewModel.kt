package com.example.myapplication

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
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
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import java.io.File

@HiltViewModel
class BookViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val chapterRepository: ChapterRepository,
    @ApplicationContext private val context: Context? = null
) : ViewModel() {

    private val _allBooks = MutableStateFlow<List<Book>>(emptyList())
    val allBooks: StateFlow<List<Book>> = _allBooks.asStateFlow()

    private val _allChaptersForBook = MutableStateFlow<List<Chapter>>(emptyList())
    val allChaptersForBook: StateFlow<List<Chapter>> = _allChaptersForBook.asStateFlow()

    //    var books by mutableStateOf<List<Book>>(emptyList())
    var currentBook by mutableStateOf<Book?>(null)
    var currentChapter by mutableStateOf<Chapter?>(null)

    // Stores the date since the book was last accessed
    var lastAccessed by mutableStateOf("")

    var scrollY = mutableStateOf(0)

    val searchQueryToHighlight = MutableStateFlow<String?>(null)

    // create an instance of bookdownloadrepository
    lateinit var bookDownloadRepo: BookDownloadRepository

    init {
            viewModelScope.launch {
                bookRepository.allBooks.collect { books ->
                    _allBooks.value = books
                }
            }
            loadBooksFromStrings()
            trackUserPosition()


    }

    // Returns all the chapters of a book
    fun loadChapters(bookId: Long) {
        viewModelScope.launch {
            chapterRepository.allChaptersForBook(bookId).collect { chapters ->
                _allChaptersForBook.value = chapters
            }
        }
    }

    // Updates the user position in the db column
    fun trackUserPosition(){
        if (context == null) return
        viewModelScope.launch {
            while(isActive){
                delay(300)
                val currentPosition = scrollY.value
                currentChapter?.let { chapter ->
                withContext(Dispatchers.IO){
                        chapterRepository.updateLastAccessedLocation(chapter.chapterId, currentPosition)
                    }
                }
            }
        }
    }

    // Get the current position of the user
    fun getLastUserPosition(chapterId: Long): Int{
        val chapter = allChaptersForBook.value.find { it.chapterId == chapterId }
        return chapter?.lastAccessedLocation ?: 0
    }

    fun selectBook(book: Book) {
        currentBook = book
        loadChapters(book.bookId)
    }

    fun selectChapter(chapter: Chapter) {
        currentChapter = chapter
    }


    // ADD DOWNLOADED BOOK
    fun addBook(book: Book, chapters: List<Chapter>) {
        viewModelScope.launch {
            val bookId = bookRepository.insertBook(book)
            chapters.forEach { chapter -> chapter.bookId = bookId }
            chapters.forEach { chapter -> chapterRepository.insertChapter(chapter) }
        }
    }

    // ADD CHAPTER OF DOWNLOADED BOOK
    fun addChapter(chapter: Chapter) {
        viewModelScope.launch {
            chapterRepository.insertChapter(chapter)
        }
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
                statusForDownload = context?.getString(R.string.status_download_start) ?: "Starting download…"
                isParsing = true
                parsingProgress = context?.getString(R.string.status_init_start) ?: "Initializing..."
                parsingPercentage = 0


                val success = withContext(Dispatchers.IO) {
                    bookDownloadRepo.downloadAndProcessBook(
                        url,
                        bookName,
                        onParsed = { parsedBook, parsedChapterBook ->
                            viewModelScope.launch {
                                addBook(parsedBook, parsedChapterBook)
                            }
                                   },
                    )
                }

                statusForDownload = if (success) {
                    context?.getString(R.string.status_download_success) ?: "Book downloaded and processed successfully!"
                } else {
                    context?.getString(R.string.status_download_fail) ?: "Failed to download and process book"
                }

            } catch (e: Exception) {
                statusForDownload = context?.getString(
                    R.string.status_download_error,
                    e.message ?: "Unknown error"
                ) ?: ""
            } finally {
                isParsing = false
                parsingProgress = ""
                parsingPercentage = 0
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

    // currently chaptercontent return path
    // get content from the path
    suspend fun loadChapterContent(chapter: Chapter): String {
        return withContext(Dispatchers.IO) {
            try {
                val file = File(chapter.chapterContent)
                if (file.exists()) {
                    file.readText()
                } else {
                    ""
                }
            } catch (e: Exception) {
                e.printStackTrace()
                ""
            }
        }
    }


    suspend fun loadAllChapterContents(chapters: List<Chapter>): List<Chapter> {
        return chapters.map { chapter ->
            val content = loadChapterContent(chapter)
            Chapter(
                bookId = chapter.bookId,
                chapterName = chapter.chapterName,
                chapterContent = content,
                lastAccessedLocation = chapter.lastAccessedLocation
            ).apply {
                chapterId = chapter.chapterId
            }
        }
    }

    // to send to exact chapter text position
    val scrollPosition = MutableStateFlow<Pair<Long, Int>?>(null)

    fun setScrollPosition(chapterId: Long, position: Int) {
        scrollPosition.value = Pair(chapterId, position)
    }

    fun selectChapterWithSearch(chapterId: Long, searchQuery: String, characterIndex: Int) {
        viewModelScope.launch {
            val chapter = allChaptersForBook.value.find { it.chapterId == chapterId }
            if (chapter != null) {
                currentChapter = chapter
                searchQueryToHighlight.value = searchQuery

                // Simple estimation: each line is about 24 pixels
                val estimatedScroll = (characterIndex / 80) * 24
                setScrollPosition(chapterId, estimatedScroll)
            }
        }
    }


    // send to chapter
    // it send around the area of the query, doesnt work super well for some book
//    fun selectChapterById(chapterId: Long, scrollToPosition: Int? = null) {
//        viewModelScope.launch {
//            val chapter = allChaptersForBook.value.find { it.chapterId == chapterId }
//            if (chapter != null) {
//                currentChapter = chapter
//
//                scrollToPosition?.let { position ->
//                    setScrollPosition(chapterId, position)
//                }
//            }
//        }
//    }

    // get all chapters os a book
    // used for the search
    suspend fun getChaptersForBook(bookId: Long): List<Chapter> {
        return try {
            chapterRepository.allChaptersForBook(bookId).first()
        } catch (e: Exception) {
            emptyList()
        }
    }


    // initialized the repo for downloading book
    fun initBookRepository() {
        if (context == null) return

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

    // initialized the books from strings.xml
   private fun downloadBooksFromStrings() {
        initBookRepository()

        val bookUrls = context?.resources?.getStringArray(R.array.book_urls) ?: emptyArray()

        viewModelScope.launch {
            bookUrls.forEach { url ->
                val bookName = url.substringAfterLast("/").substringBeforeLast(".")
                downloadBook(url, bookName)
            }
        }
    }

    //load the books from the strings
    private fun loadBooksFromStrings() {
        if( context == null) return
        viewModelScope.launch {
            val currentBooks = bookRepository.getAllBooksOnce()
            if (currentBooks.isEmpty()) {
                downloadBooksFromStrings()
            }
        }
    }
    fun getCurrentChapterFilePath(): String? {
        return currentChapter?.chapterContent
    }

}