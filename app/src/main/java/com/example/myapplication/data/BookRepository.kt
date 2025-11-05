package com.example.myapplication.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BookRepository @Inject constructor(
    private val bookDao: BookDao
) {
    val allBooks: Flow<List<Book>> = bookDao.getAllBooks()

    fun findBook(title: String): Flow<List<Book>>{
        return bookDao.findBook(title)
    }

    suspend fun insertBook(newBook: Book): Int {
        val iD = bookDao.insertBook(newBook)
        return iD.toInt()
    }

    suspend fun deleteBook(title: String){
        bookDao.deleteBook(title)
    }

    // for strings.xml
    suspend fun getAllBooksOnce(): List<Book> {
        return bookDao.getAllBooksOnce()
    }

}