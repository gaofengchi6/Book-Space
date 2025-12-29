package com.example.myapplication.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class BookRepository @Inject constructor(
    private val bookDao: BookDao
) {
    /***
     * @return allBooks
     * Returns a flow list of all books in the repository
     */
    val allBooks: Flow<List<Book>> = bookDao.getAllBooks()

    /***
     * @param newBook
     * @return Long
     * Inserts a book into the database and returns it's primary key (the book ID)
     */
    suspend fun insertBook(newBook: Book): Long {
        val iD = bookDao.insertBook(newBook)
        return iD
    }

    /***
     * @return List<Book>
     * Fetches all the book in string.xml when the app is launched
     */
    suspend fun getAllBooksOnce(): List<Book> {
        return bookDao.getAllBooksOnce()
    }

    /***
     * @param book
     * Stores the last visited value
     */
    suspend fun updateLastAccessed(book: Book){
        val currentDate = LocalDate.now().toString()
        bookDao.updateLastAccessed(book.bookId, currentDate)
    }

//    suspend fun deleteBook(title: String){
//        bookDao.deleteBook(title)
//    }
//    fun findBook(title: String): Flow<List<Book>>{
//        return bookDao.findBook(title)
//    }
}