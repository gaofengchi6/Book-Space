package com.example.myapplication.utility
import android.R
import android.content.Context
import java.io.File
import com.example.myapplication.utility.FileRepository

// to keep the download and storing of book(s)
class BookDownloadRepository(val context: Context) {

    val fileRepo = FileRepository(context);


    fun downloadBook(url: String, nameOfBook: String) {
        try {
            // create folder and then create a zip containing the book
            val downloadBookZipFolder = fileRepo.createFile(nameOfBook, "$nameOfBook.zip")

        } catch (e: Exception) {
            return
        }
    }
}