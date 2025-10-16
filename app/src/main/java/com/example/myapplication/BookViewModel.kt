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

    fun loadMockBooks() {
        val sampleChapters = listOf(
            Chapter("1", "Chapter 1: The Beginning", "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Donec auctor pharetra mauris eu faucibus. Nullam justo tellus, viverra eu nibh nec, malesuada facilisis ante. Nam elementum orci est. Pellentesque fermentum sapien enim, a tincidunt leo vulputate non. Duis gravida sem quis orci eleifend, vel efficitur ante venenatis. Ut posuere ipsum ut ligula sollicitudin, id facilisis arcu finibus. Nullam eu sollicitudin sem. Nam ornare, nulla quis interdum tempor, tortor urna lobortis sem, ac commodo tortor ligula a libero. Suspendisse venenatis lorem id massa rutrum, at sagittis quam faucibus.\n" +
                    "\n" +
                    "Aliquam maximus quam risus, eu gravida libero tempor auctor. Cras finibus, dolor vel mollis laoreet, dolor turpis laoreet metus, et condimentum massa est ut arcu. Donec blandit feugiat ligula ut egestas. Nulla lobortis urna a erat pharetra, ut egestas lorem elementum. Orci varius natoque penatibus et magnis dis parturient montes, nascetur ridiculus mus. Ut porttitor, ante id ultricies pellentesque, justo tortor feugiat ligula, ac volutpat erat felis nec neque. Vestibulum nec enim blandit dui lobortis aliquet. Aliquam dignissim posuere maximus. Sed rhoncus mattis arcu, ut vulputate tortor euismod ut. Suspendisse scelerisque rutrum eleifend. Donec eu nisi in arcu blandit vehicula. Duis purus lacus, mollis eget eleifend ut, viverra molestie felis. Nulla augue erat, egestas id tincidunt ut, luctus id sapien. Maecenas lobortis magna et mauris ultrices condimentum. Nullam sodales dolor nec dignissim venenatis. Orci varius natoque penatibus et magnis dis parturient montes, nascetur ridiculus mus.\n" +
                    "\n" +
                    "Mauris congue ultricies tellus eu pellentesque. Aliquam non velit aliquet, volutpat neque molestie, porta dolor. Donec a turpis lorem. Mauris venenatis, nisi in tincidunt cursus, eros nibh tempus lacus, quis blandit augue turpis ac velit. Integer auctor risus in dolor bibendum commodo. Sed eget nisl urna. Vivamus porta ac sem quis bibendum. Orci varius natoque penatibus et magnis dis parturient montes, nascetur ridiculus mus. Aenean at neque est. Vivamus non placerat massa, ac placerat quam. Curabitur imperdiet est nunc, vehicula ornare ipsum commodo vitae.\n" +
                    "\n" +
                    "Aliquam erat volutpat. Praesent convallis mi id sapien faucibus volutpat. Suspendisse potenti. Sed pellentesque magna eu dui placerat cursus. Integer a massa sed enim tempor lacinia quis eget nibh. Aliquam urna nunc, semper in neque non, dapibus consequat neque. Aliquam pretium tortor sed arcu consequat viverra. Duis gravida odio ut arcu pharetra maximus. Aenean sagittis feugiat lorem, sed lacinia metus aliquam vitae. Aliquam ligula urna, congue id sollicitudin vel, malesuada eget erat. Nullam eget auctor ex. Maecenas nisi libero, viverra non viverra id, dapibus vitae leo.\n" +
                    "\n" +
                    "Cras non odio pretium eros eleifend aliquam. Vestibulum egestas ultrices nunc non sollicitudin. Nulla imperdiet, ligula quis cursus iaculis, tellus neque rutrum metus, at tincidunt augue libero sed magna. Mauris tincidunt tortor nec nisl tincidunt, vitae dictum mi euismod. Nam vitae interdum nulla, ac aliquet lacus. Ut ac neque ligula. Vivamus posuere felis massa, id lacinia augue egestas vitae. Ut eget diam imperdiet, pretium sem ut, vestibulum ex. Sed eleifend ultricies libero vitae placerat. Donec pellentesque egestas augue, nec iaculis metus tincidunt a. Ut ac feugiat lectus. Vivamus porttitor lorem ac massa rhoncus volutpat. Sed ultrices mollis nisi eget aliquam. Maecenas sit amet libero et erat sagittis congue.", 1),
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


    fun addBook(book: Book) {
        books += book
    }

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




