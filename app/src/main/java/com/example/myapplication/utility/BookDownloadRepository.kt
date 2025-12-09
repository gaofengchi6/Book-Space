package com.example.myapplication.utility

import android.content.Context
import android.os.Environment
import com.example.myapplication.R
import com.example.myapplication.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

class BookDownloadRepository(private val context: Context) {

    private val fileRepo = FileRepository(context)
    private val parser = HtmlBookParser(context)
    private var progressCallback: ((String, Int) -> Unit)? = null

    fun setProgressCallback(callback: (String, Int) -> Unit) {
        progressCallback = callback
    }

    // download a book and create the process message along it
    suspend fun downloadAndProcessBook(
        url: String,
        bookName: String,
        onParsed: ((Book, List<Chapter>) -> Unit)? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val bookFolder = prepareFolders(bookName)
            val extractedFolder = File(bookFolder, "extracted")
            val chaptersFolder = File(bookFolder, "chapters")
            val zipFile = downloadBook(url, bookName) ?: return@withContext false
            extractBook(zipFile, extractedFolder)
            val parseSuccess = parseBookContent(
                extractedFolder,
                chaptersFolder,
                bookFolder,
                url,
                onParsed
            )
            cleanupDownloads()
            parseSuccess
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     *  Folder setup
     * */
    private fun prepareFolders(bookName: String): File {
        val booksDir = File(context.getExternalFilesDir(null), "Books").apply { mkdirs() }
        val bookFolder = File(booksDir, bookName).apply { mkdirs() }
        File(bookFolder, "extracted").mkdirs()
        File(bookFolder, "chapters").mkdirs()
        return bookFolder
    }

    /**
     *  Book Download
     * */
    private fun downloadBook(url: String, bookName: String): File? {
        progressCallback?.invoke(context.getString(R.string.msg_downloading_book), 0)
        val downloadFile = fileRepo.createFile(bookName, "$bookName.zip")
        val success = fileRepo.downloadFile(url, downloadFile)
        return if (success) downloadFile else null
    }

    /**
     *  Extract a downloaded book
     * */
    private fun extractBook(downloadFile: File, extractedFolder: File) {
        progressCallback?.invoke(context.getString(R.string.msg_extracting_files), 25)
        if (downloadFile.extension == "zip") {
            UnzipUtils.unzip(downloadFile, extractedFolder.absolutePath)
            downloadFile.delete()
        } else {
            downloadFile.moveTo(File(extractedFolder, downloadFile.name))
        }
    }
    /**
     *  Parse book
     * */
    private suspend fun parseBookContent(
        extractedFolder: File,
        chaptersFolder: File,
        bookFolder: File,
        url: String,
        onParsed: ((Book, List<Chapter>) -> Unit)?
    ): Boolean {
        progressCallback?.invoke(context.getString(R.string.msg_parsing_content), 50)

        var success = true

        parser.parseBookFolder(extractedFolder, chaptersFolder).collect { result ->
            when (result) {
                is ParseResult.Success -> handleParseSuccess(result, extractedFolder, bookFolder, url, onParsed)
                is ParseResult.Progress -> handleParseProgress(result)
                is ParseResult.Failure -> {
                    success = false
                    val msg = context.getString(
                        R.string.msg_failed_to_parse,
                        result.throwable.message ?: context.getString(R.string.unknown_error)
                    )
                    progressCallback?.invoke(msg, 0)
                    result.throwable.printStackTrace()
                }
            }
        }

        return success
    }

    /**
     *  Handle Successful parse
     * */
    private fun handleParseSuccess(
        result: ParseResult.Success,
        extractedFolder: File,
        bookFolder: File,
        url: String,
        onParsed: ((Book, List<Chapter>) -> Unit)?
    ) {
        val msg = context.getString(
            R.string.msg_parsed_chapters,
            result.chapters.size,
            result.title
        )
        progressCallback?.invoke(msg, 100)
        val coverPath = findCoverImage(extractedFolder)
        val parsedBook = Book(
            title = result.title,
            authorName = result.author ?: "Unknown",
            bookCover = coverPath ?: "",
            lastAccessed = LocalDate.now().toString(),
            storageURL = bookFolder.absolutePath,
            sourceURL = url
        )

        val parsedChapters = result.chapters.map {
            Chapter(
                bookId = parsedBook.bookId,
                chapterName = it.nameWithoutExtension,
                chapterContent = it.absolutePath,
                lastAccessedLocation = 0,
                lastSentenceRead = 0
            )
        }

        onParsed?.invoke(parsedBook, parsedChapters)
    }

    /**
     *  Parse process event handling
     * */
    private fun handleParseProgress(result: ParseResult.Progress) {
        when (val progress = result.progress) {
            is ParseProgress.Message -> progressCallback?.invoke(progress.text, 50)
            is ParseProgress.Percent -> {
                val scaled = 50 +(progress.value /2)
                val msg = context.getString(R.string.msg_parsing_progress, progress.value)
                progressCallback?.invoke(msg, scaled)
            }
            is ParseProgress.Done -> progressCallback?.invoke(context.getString(R.string.msg_parsing_completed), 100)
        }
    }

    /**
     *  Download cleanup
     * */
    private fun cleanupDownloads() {
        val downloadDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        downloadDir?.listFiles()?.forEach { it.delete() }
        downloadDir?.delete()
    }

    private fun File.moveTo(target: File): File {
        val result = copyTo(target)
        delete()
        return result
    }
}
