package com.example.myapplication

import android.content.Context
import android.os.Environment
import com.example.myapplication.data.HtmlBookParser
import com.example.myapplication.utility.BookDownloadRepository
import com.example.myapplication.utility.FileRepository
import java.io.File
import com.example.myapplication.data.ParseResult
import com.example.myapplication.data.ParseProgress
import com.example.myapplication.utility.UnzipUtils
import io.mockk.*
import junit.framework.TestCase
import org.junit.Assert.*
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.nio.file.Files

class BookDownloadRepositoryTest {

    private lateinit var mockContext: Context
    private lateinit var mockFileRepo: FileRepository
    private lateinit var mockParser: HtmlBookParser
    private lateinit var repository: BookDownloadRepository

    private lateinit var tempDir: File

    @Before
    fun setUp() {
        mockContext = mockk(relaxed = true)
        mockFileRepo = mockk()
        mockParser = mockk()
        tempDir = Files.createTempDirectory("bookDownloadTest").toFile()

        val booksDir = File(tempDir, "Books").apply { mkdirs() }
        val downloadsDir = File(tempDir, "downloads").apply { mkdirs() }

        every { mockContext.getExternalFilesDir(null) } returns tempDir
        every { mockContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) } returns downloadsDir
        repository = spyk(BookDownloadRepository(mockContext))
        // get rid of some dependencies
        val fileRepoField = BookDownloadRepository::class.java.getDeclaredField("fileRepo")
        fileRepoField.isAccessible = true
        fileRepoField.set(repository, mockFileRepo)

        val parserField = BookDownloadRepository::class.java.getDeclaredField("parser")
        parserField.isAccessible = true
        parserField.set(repository, mockParser)
        // reference: https://www.baeldung.com/kotlin/mockk-spy
        // reference: https://stackoverflow.com/questions/62817971/how-to-use-spyk
        // essentially to emulate downloading a book
    }

    @After
    fun tearDown() {
        tempDir.deleteRecursively()
        unmockkAll()
    }

    @Test
    fun `downloadAndProcessBook returns true when parsing succeeds`() = runBlocking {
        val fakeZip = File(tempDir, "book.zip").apply { writeText("fake") }
        every { mockFileRepo.createFile(any(), any()) } returns fakeZip
        every { mockFileRepo.downloadFile(any(), any()) } returns true
        mockkObject(UnzipUtils)
        every { UnzipUtils.unzip(any(), any()) } just runs
        coEvery {
            mockParser.parseBookFolder(any(), any())
        } returns flow {
            emit(ParseResult.Progress(ParseProgress.Done))
            emit(ParseResult.Success("My Test Book", "Author", listOf(File("ch1.html"))))
        }

        val result = repository.downloadAndProcessBook("https://example.com/book.zip", "MyBook")

        assertTrue(result)
        verify { mockFileRepo.downloadFile("https://example.com/book.zip", fakeZip)}
        verify { UnzipUtils.unzip(fakeZip, match { it.contains("extracted") }) }
        coVerify { mockParser.parseBookFolder(match { it.name == "extracted" }, any()) }
    }

    @Test
    // if you get an error in console, its bc of the printStackTrace, theres no error
    fun `downloadAndProcessBook returns false when parser fails`() = runBlocking {
        val fakeZip = File(tempDir, "book.zip").apply { writeText("fake") }
        every { mockFileRepo.createFile(any(), any()) } returns fakeZip
        every { mockFileRepo.downloadFile(any(), any()) } returns true

        mockkObject(UnzipUtils)
        every { UnzipUtils.unzip(any(), any()) } just runs

        coEvery {
            mockParser.parseBookFolder(any(), any())
        } returns flow {
            emit(ParseResult.Failure(Exception("Parsing failed!")))
        }

        val result = repository.downloadAndProcessBook("https://example.com/book.zip", "MyBook")

        assertFalse(result)
        verify { UnzipUtils.unzip(any(), any()) }
        coVerify { mockParser.parseBookFolder(any(), any()) }
    }

    @Test
    fun `downloadAndProcessBook returns false when download fails`() = runBlocking {
        every { mockContext.getExternalFilesDir(null) } returns tempDir
        every { mockContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) } returns tempDir
        val fakeZip = File(tempDir, "book.zip").apply { writeText("fake") }

        every { mockFileRepo.createFile(any(), any()) } returns fakeZip
        every { mockFileRepo.downloadFile(any(), any()) } returns false
        mockkObject(UnzipUtils)
        every { UnzipUtils.unzip(any(), any()) } just runs
        val result = repository.downloadAndProcessBook("https://example.com/fail.zip", "Book")
        assertFalse(result)
        verify(exactly = 1) { mockFileRepo.downloadFile("https://example.com/fail.zip", fakeZip) }
        verify(exactly = 0) { UnzipUtils.unzip(any(), any()) }
    }


    @Test
    fun `downloadAndProcessBook returns false when parser throws exception`() = runBlocking {
        val fakeZip = File(tempDir, "book.zip").apply { writeText("fake") }
        every { mockFileRepo.createFile(any(), any()) } returns fakeZip
        every { mockFileRepo.downloadFile(any(), any()) } returns true

        mockkObject(UnzipUtils)
        every { UnzipUtils.unzip(any(), any()) } just runs
        coEvery {
            mockParser.parseBookFolder(any(), any())
        } throws RuntimeException("Unexpected parse crash")

        val result = repository.downloadAndProcessBook("https://example.com/parserCrash.zip", "Book")
        assertFalse(result)
        verify { UnzipUtils.unzip(any(), any()) }
        coVerify { mockParser.parseBookFolder(any(), any()) }
    }
    @Test
    fun `downloadAndProcessBook returns false when file creation fails`() = runBlocking {
        every { mockFileRepo.createFile(any(), any()) } throws RuntimeException("Cannot create file")
        val result = repository.downloadAndProcessBook("https://example.com/book.zip", "Book")
        assertFalse(result)
        verify(exactly = 0) { mockFileRepo.downloadFile(any(), any()) }
    }




}