package com.example.myapplication.utility

import android.content.Context
import android.os.Environment
import com.example.myapplication.R
import com.example.myapplication.data.Book
import com.example.myapplication.data.Chapter
import com.example.myapplication.data.HtmlBookParser
import com.example.myapplication.data.ParseProgress
import com.example.myapplication.data.ParseResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

class BookDownloadRepository(val context: Context) {

    private val fileRepo = FileRepository(context)
    private val parser = HtmlBookParser(context)
    private var progressCallback: ((String, Int) -> Unit)? = null

    fun setProgressCallback(callback: (String, Int) -> Unit) {
        this.progressCallback = callback
    }

    suspend fun downloadAndProcessBook(
        url: String,
        bookName: String,
        onParsed: ((Book, List<Chapter>) -> Unit)? = null,
//        onParsedChapter: ((Chapter) -> Unit)? = null
    ): Boolean = withContext(Dispatchers.IO) {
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
            progressCallback?.invoke("Downloading book...", 0)
            val downloadFile = fileRepo.createFile(bookName, "$bookName.zip")
            val success = fileRepo.downloadFile(url, downloadFile)
            if (!success) return@withContext false

            // Unzip
            progressCallback?.invoke(context.getString(R.string.msg_extracting_files), 25)
            if (downloadFile.extension == "zip") {
                UnzipUtils.unzip(downloadFile, extractedFolder.absolutePath)
                downloadFile.delete()
            } else {
                downloadFile.moveTo(File(extractedFolder, downloadFile.name))
            }


            progressCallback?.invoke(context.getString(R.string.msg_parsing_content), 50)
            var parsingSuccess = true

            parser.parseBookFolder(extractedFolder, chaptersFolder).collect { result ->
                when (result) {
                    is ParseResult.Success -> {
                        progressCallback?.invoke(
                            "Parsed ${result.chapters.size} chapters for '${result.title}'",
                            100
                        )

                        val msg = context.getString(
                            R.string.msg_parsed_chapters,
                            result.chapters.size,
                            result.title
                        )

                        progressCallback?.invoke(msg, 100)

                        // CREATE BOOK
                        /** The parsing succeeds, the parser returns the Book metadata snd creates the Book Object **/
                        val parsedBook = Book(
                            title = result.title,
                            authorName = result.author ?: "Unknown",
                            bookCover = "Empty String",
                            lastAccessed = LocalDate.now().toString()
                        )
                        /** Calls the onParsed callback function to insert the Book into the DB **/
//                        onParsed?.invoke(parsedBook)

                        // CREATE CHAPTER
                        /** Maps through each chapter files and for each returns the corresponding metadata **/
                        val parsedChapterBook = result.chapters.mapIndexed { index, value ->
                            Chapter(
                                bookId = parsedBook.bookId,
                                chapterName = value.nameWithoutExtension,
                                chapterContent = value.absolutePath,
                                lastAccessedLocation = 0
                            )
                        }
                        /*** After building the chapter list, it invokes the callback **/
//                        parsedChapterBook.forEach() { chapter ->
//                            onParsedChapter?.invoke(chapter)
//                        }

                        onParsed?.invoke(parsedBook, parsedChapterBook)

                        println("Parsed ${result.chapters.size} chapters for '${result.title}'")
                    }

                    is ParseResult.Progress -> {
                        when (val progress = result.progress) {
                            is ParseProgress.Message -> {
                                progressCallback?.invoke(progress.text, 50)
                                println("Progress: ${progress.text}")
                            }

                            is ParseProgress.Percent -> {
                                val scaledPercent = 50 + (progress.value / 2)
                                val msg =
                                    context.getString(R.string.msg_parsing_progress, progress.value)
                                progressCallback?.invoke(msg, scaledPercent)
                                println("Progress: ${progress.value}%")
                            }

                            is ParseProgress.Done -> {
                                progressCallback?.invoke("Parsing completed", 100)
                                println("Parsing completed")
                            }
                        }
                    }

                    is ParseResult.Failure -> {
                        parsingSuccess = false
                        progressCallback?.invoke("Failed to parse: ${result.throwable.message}", 0)
                        println("Failed to parse: ${result.throwable.message}")
                        result.throwable.printStackTrace()
                    }
                }
            }
            // delete extra folders
            val downloadDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            downloadDir?.listFiles()?.forEach { file ->
                file.delete()
            }
            downloadDir?.delete()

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
