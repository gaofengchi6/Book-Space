package com.example.myapplication.utility

import android.content.Context
import com.example.myapplication.data.Book
import com.example.myapplication.data.HtmlBookParser
import com.example.myapplication.data.ParseResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.io.File

class BookDownloadRepository(val context: Context) {

    private val fileRepo = FileRepository(context)
    private val parser = HtmlBookParser()

    suspend fun downloadAndProcessBook(url: String, bookName: String, onParsed: ((Book) -> Unit)? = null): Boolean = withContext(Dispatchers.IO)  {
         try {
            // Create folders
            val booksDir = File(context.getExternalFilesDir(null), "Books")
            if (!booksDir.exists()) booksDir.mkdirs()

            val bookFolder = File(booksDir, bookName)
            if (!bookFolder.exists()) bookFolder.mkdirs()
            // reference: https://stackoverflow.com/questions/58210776/kotlin-how-can-i-create-a-directory-mkdir-is-not-working
            val extractedFolder = File(bookFolder, "extracted")
            if (!extractedFolder.exists()) extractedFolder.mkdirs()

            val chaptersFolder = File(bookFolder, "chapters")
            if (!chaptersFolder.exists()) chaptersFolder.mkdirs()

            // Download the book zip
            val downloadFile = fileRepo.createFile(bookName, "$bookName.zip")
            val success = fileRepo.downloadFile(url, downloadFile)
            if (!success) return@withContext false

            // Unzip
            if (downloadFile.extension == "zip") {
                UnzipUtils.unzip(downloadFile, extractedFolder.absolutePath)
                downloadFile.delete()
            } else {
                downloadFile.moveTo(File(extractedFolder, downloadFile.name))
            }

            // Parse and save chapters, add temp debug statements (to be removed after finishing)
            var parsingSuccess = true

                parser.parseBookFolder(extractedFolder, chaptersFolder).collect { result ->
                    when (result) {
                        is ParseResult.Success -> {
                            val parsedBook = Book(
                                title = result.title,
                                authorName = result.author ?: "Unknown",
                                bookCover = "Empty String",
                                lastAccessed = "2025-11-01"
                            )
                            onParsed?.invoke(parsedBook)
                            println("Parsed ${result.chapters.size} chapters for '${result.title}'")
                        }
                        is ParseResult.Progress -> {
                            println("Progress: ${result.progress}")
                        }
                        is ParseResult.Failure -> {
                            parsingSuccess = false
                            println("Failed to parse: ${result.throwable.message}")
                            result.throwable.printStackTrace()
                        }
                    }
                }


            parsingSuccess
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // helper for moving file
    private fun File.moveTo(target: File): File {
        val result = this.copyTo(target)
        this.delete()
        return result
    }
}
