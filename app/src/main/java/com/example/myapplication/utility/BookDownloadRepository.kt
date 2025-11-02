package com.example.myapplication.utility

import android.content.Context
import com.example.myapplication.data.HtmlBookParser
import com.example.myapplication.data.ParseResult
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class BookDownloadRepository(val context: Context) {

    private val fileRepo = FileRepository(context)
    private val parser = HtmlBookParser()

    fun downloadAndProcessBook(url: String, bookName: String): Flow<String> = flow {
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
            emit("Downloading book in progress")
            val downloadFile = fileRepo.createFile(bookName, "$bookName.zip")
            val success = fileRepo.downloadFile(url, downloadFile)
            if (!success) {
                emit("Download failed.")
                return@flow
            }

            // Unzip
            emit("Unzipping files in progress")
            if (downloadFile.extension == "zip") {
                UnzipUtils.unzip(downloadFile, extractedFolder.absolutePath)
                downloadFile.delete()
            } else {
                downloadFile.moveTo(File(extractedFolder, downloadFile.name))
            }

            // Parse and save chapters, add temp debug statements (to be removed after finishing)
            emit("Parsing book in progress")
            var parsingSuccess = true
            runBlocking {
                parser.parseBookFolder(extractedFolder, chaptersFolder).collect { result ->
                    when (result) {
                        is ParseResult.Success -> {
                            println("Parsed ${result.chapters.size} chapters for '${result.title}'")
                        }
                        is ParseResult.Progress -> {
                            println("Progress: ${result.progress}")
                        }
                        is ParseResult.Failure -> {
                            parsingSuccess = false
                            emit("Failed to parse book.")
                            println("Failed to parse: ${result.throwable.message}")
                            result.throwable.printStackTrace()
                        }
                    }
                }
            }

            if (parsingSuccess) {
                emit("Book creation finished!")
            } else {
                emit("Book creation failed.")
            }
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
