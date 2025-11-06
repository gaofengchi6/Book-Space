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

        // reference: https://www.baeldung.com/kotlin/mockk-spy
        // reference: https://stackoverflow.com/questions/62817971/how-to-use-spyk
        // essentially to emulate downloading a book
        repository = spyk(BookDownloadRepository(mockContext))

        // get rid of some dependencies
        repository.apply {
            val fileRepoField = BookDownloadRepository::class.java.getDeclaredField("fileRepo")
            fileRepoField.isAccessible = true
            fileRepoField.set(this, mockFileRepo)

            val parserField = BookDownloadRepository::class.java.getDeclaredField("parser")
            parserField.isAccessible = true
            parserField.set(this, mockParser)
        }
    }

    @After
    fun tearDown() {
        tempDir.deleteRecursively()
        unmockkAll()
    }

    @Test
    fun downloadAndProcessBookTest() = runBlocking {

        val fakeZip = File(tempDir, "book.zip").apply { writeText("fake") }

        every { mockFileRepo.createFile(any(), any()) } returns fakeZip
        every { mockFileRepo.downloadFile(any(), any()) } returns true

        coEvery {
            mockParser.parseBookFolder(any(), any())
        } returns flow {
            emit(ParseResult.Progress(ParseProgress.Done))
            emit(
                ParseResult.Success(
                    title = "My Test Book",
                    author = "Author",
                    chapters = listOf(File("Chapter1.html"), File("Chapter2.html"))
                )
            )
        }

        mockkObject(UnzipUtils)
        every { UnzipUtils.unzip(any(), any()) } just runs


        val result = repository.downloadAndProcessBook("https://example.com/book.zip", "MyBook")


        TestCase.assertTrue(result)
        verify { mockFileRepo.downloadFile("https://example.com/book.zip", fakeZip) }
        verify { UnzipUtils.unzip(fakeZip, match { it.contains("extracted") }) }
    }

    @Test
    // if you get an error in console, its bc of the printStackTrace, theres no error
    fun downloadAndProcessBook_ReturnFalseTest() = runBlocking {
        val fakeZip = File(tempDir, "book.zip")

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


        TestCase.assertFalse(result)
        verify { UnzipUtils.unzip(any(), any()) }
    }

    @Test
    fun downloadAndProcessBook_DownloadFails_FalseTest() = runBlocking {
        val fakeZip = File(tempDir, "book.zip")

        every { mockFileRepo.createFile(any(), any()) } returns fakeZip
        every { mockFileRepo.downloadFile(any(), any()) } returns false

        val result = repository.downloadAndProcessBook("https://example.com/book.zip", "MyBook")

        TestCase.assertFalse(result)
        verify(exactly = 0) { mockParser.parseBookFolder(any(), any()) }
    }

    @Test
    fun downloadAndProcessBook_NonZipFile_FailTest() = runBlocking {
        val fakeFile = File(tempDir, "book.epub").apply { writeText("fake epub content") }

        every { mockFileRepo.createFile(any(), any()) } returns fakeFile
        every { mockFileRepo.downloadFile(any(), any()) } returns true

        coEvery {
            mockParser.parseBookFolder(any(), any())
        } returns flow {
            emit(ParseResult.Progress(ParseProgress.Done))
            emit(ParseResult.Success("My Book", "Author", emptyList()))
        }

        mockkObject(UnzipUtils)
        every { UnzipUtils.unzip(any(), any()) } just runs

        val result = repository.downloadAndProcessBook("https://example.com/book.epub", "MyBook")

        TestCase.assertTrue(result)
        verify(exactly = 0) { UnzipUtils.unzip(any(), any()) }
    }

    @Test
    fun downloadAndProcessBook_Exception_FailTest() = runBlocking {
        every { mockFileRepo.createFile(any(), any()) } throws Exception("File creation failed")

        val result = repository.downloadAndProcessBook("https://example.com/book.zip", "MyBook")

        TestCase.assertFalse(result)
    }

    @Test
    fun downloadAndProcessBook_ProgressTest() = runBlocking {
        val fakeZip = File(tempDir, "book.zip").apply { writeText("fake") }
        val progressMessages = mutableListOf<String>()
        val progressPercentages = mutableListOf<Int>()

        repository.setProgressCallback { message, percent ->
            progressMessages.add(message)
            progressPercentages.add(percent)
        }

        every { mockFileRepo.createFile(any(), any()) } returns fakeZip
        every { mockFileRepo.downloadFile(any(), any()) } returns true

        coEvery {
            mockParser.parseBookFolder(any(), any())

        } returns flow {
            emit(ParseResult.Progress(ParseProgress.Message("Parsing chapter 1")))
            emit(ParseResult.Progress(ParseProgress.Percent(50)))
            emit(ParseResult.Progress(ParseProgress.Done))
            emit(ParseResult.Success("Test Book", "Author", emptyList()))
        }

        mockkObject(UnzipUtils)
        every { UnzipUtils.unzip(any(), any()) } just runs

        val result = repository.downloadAndProcessBook("https://example.com/book.zip", "MyBook")

        TestCase.assertTrue(result)
        TestCase.assertTrue(progressMessages.isNotEmpty())
        TestCase.assertTrue(progressPercentages.isNotEmpty())
    }

    @Test
    fun downloadAndProcessBook_NoChapterTest() = runBlocking {
        val fakeZip = File(tempDir, "book.zip").apply { writeText("fake") }

        every { mockFileRepo.createFile(any(), any()) } returns fakeZip
        every { mockFileRepo.downloadFile(any(), any()) } returns true

        coEvery {
            mockParser.parseBookFolder(any(), any())
        } returns flow {
            emit(ParseResult.Progress(ParseProgress.Done))
            emit(ParseResult.Success("Empty Book", "Author", emptyList()))
        }

        mockkObject(UnzipUtils)
        every { UnzipUtils.unzip(any(), any()) } just runs

        val result = repository.downloadAndProcessBook("https://example.com/book.zip", "MyBook")

        TestCase.assertTrue(result)
    }

    @Test
    fun downloadAndProcessBook_FolderAlreadyExistTest() = runBlocking {
        val booksDir = File(tempDir, "Books").apply { mkdirs() }
        val bookFolder = File(booksDir, "MyBook").apply { mkdirs() }
        val extractedFolder = File(bookFolder, "extracted").apply { mkdirs() }
        val chaptersFolder = File(bookFolder, "chapters").apply { mkdirs() }

        val fakeZip = File(tempDir, "book.zip").apply { writeText("fake") }

        every { mockFileRepo.createFile(any(), any()) } returns fakeZip
        every { mockFileRepo.downloadFile(any(), any()) } returns true

        coEvery {
            mockParser.parseBookFolder(any(), any())
        } returns flow {
            emit(ParseResult.Progress(ParseProgress.Done))
            emit(ParseResult.Success("Test Book", "Author", emptyList()))
        }

        mockkObject(UnzipUtils)
        every { UnzipUtils.unzip(any(), any()) } just runs

        val result = repository.downloadAndProcessBook("https://example.com/book.zip", "MyBook")

        TestCase.assertTrue(result)
    }

    @Test
    fun downloadAndProcessBook_ExceptionProcessing_FalseTest() = runBlocking {
        // given
        val fakeZip = File(tempDir, "book.zip").apply { writeText("fake") }

        every { mockFileRepo.createFile(any(), any()) } returns fakeZip
        every { mockFileRepo.downloadFile(any(), any()) } returns true

        mockkObject(UnzipUtils)
        every { UnzipUtils.unzip(any(), any()) } throws Exception("Unzip failed!")

        val result = repository.downloadAndProcessBook("https://example.com/book.zip", "MyBook")

        TestCase.assertFalse(result)
    }


    @Test
    fun downloadAndProcessBook_NullAuthor_Test() = runBlocking {
        val fakeZip = File(tempDir, "book.zip").apply { writeText("fake") }

        every { mockFileRepo.createFile(any(), any()) } returns fakeZip
        every { mockFileRepo.downloadFile(any(), any()) } returns true

        coEvery {
            mockParser.parseBookFolder(any(), any())
        } returns flow {
            emit(ParseResult.Progress(ParseProgress.Done))
            emit(ParseResult.Success("Test Book", null, emptyList()))
        }

        mockkObject(UnzipUtils)
        every { UnzipUtils.unzip(any(), any()) } just runs

        val result = repository.downloadAndProcessBook("https://example.com/book.zip", "MyBook")

        TestCase.assertTrue(result)
    }

    @Test
    fun downloadAndProcessBook_EmptyAuthor_tTest() = runBlocking {
        val fakeZip = File(tempDir, "book.zip").apply { writeText("fake") }

        every { mockFileRepo.createFile(any(), any()) } returns fakeZip
        every { mockFileRepo.downloadFile(any(), any()) } returns true

        coEvery {
            mockParser.parseBookFolder(any(), any())
        } returns flow {
            emit(ParseResult.Progress(ParseProgress.Done))
            emit(ParseResult.Success("Test Book", "", emptyList()))
        }

        mockkObject(UnzipUtils)
        every { UnzipUtils.unzip(any(), any()) } just runs

        val result = repository.downloadAndProcessBook("https://example.com/book.zip", "MyBook")

        TestCase.assertTrue(result)
    }

    @Test
    fun downloadAndProcessBook_NullDownloadDir_Test() = runBlocking {
        val fakeZip = File(tempDir, "book.zip").apply { writeText("fake") }

        every { mockFileRepo.createFile(any(), any()) } returns fakeZip
        every { mockFileRepo.downloadFile(any(), any()) } returns true
        every { mockContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) } returns null

        coEvery {
            mockParser.parseBookFolder(any(), any())
        } returns flow {
            emit(ParseResult.Progress(ParseProgress.Done))
            emit(ParseResult.Success("Test Book", "Author", emptyList()))
        }

        mockkObject(UnzipUtils)
        every { UnzipUtils.unzip(any(), any()) } just runs

        val result = repository.downloadAndProcessBook("https://example.com/book.zip", "MyBook")

        TestCase.assertTrue(result)
    }

    @Test
    fun downloadAndProcessBook_OnlyMessageProgressTest() = runBlocking {
        val fakeZip = File(tempDir, "book.zip").apply { writeText("fake") }
        val progressMessages = mutableListOf<String>()

        repository.setProgressCallback { message, _ -> progressMessages.add(message) }

        every { mockFileRepo.createFile(any(), any()) } returns fakeZip
        every { mockFileRepo.downloadFile(any(), any()) } returns true

        coEvery {
            mockParser.parseBookFolder(any(), any())
        } returns flow {
            // no percent
            emit(ParseResult.Progress(ParseProgress.Message("Starting parsing")))
            emit(ParseResult.Progress(ParseProgress.Message("Processing chapters")))
            emit(ParseResult.Progress(ParseProgress.Done))
            emit(ParseResult.Success("Test Book", "Author", emptyList()))
        }

        mockkObject(UnzipUtils)
        every { UnzipUtils.unzip(any(), any()) } just runs

        val result = repository.downloadAndProcessBook("https://example.com/book.zip", "MyBook")

        TestCase.assertTrue(result)
        TestCase.assertTrue(progressMessages.size >= 2)
    }

    @Test
    fun downloadAndProcessBook_NoProgress_Test() = runBlocking {
        val fakeZip = File(tempDir, "book.zip").apply { writeText("fake") }


        every { mockFileRepo.createFile(any(), any()) } returns fakeZip
        every { mockFileRepo.downloadFile(any(), any()) } returns true

        coEvery {
            mockParser.parseBookFolder(any(), any())
        } returns flow {
            emit(ParseResult.Progress(ParseProgress.Message("Test")))
            emit(ParseResult.Progress(ParseProgress.Percent(50)))
            emit(ParseResult.Progress(ParseProgress.Done))
            emit(ParseResult.Success("Test Book", "Author", emptyList()))
        }

        mockkObject(UnzipUtils)
        every { UnzipUtils.unzip(any(), any()) } just runs

        val result = repository.downloadAndProcessBook("https://example.com/book.zip", "MyBook")

        TestCase.assertTrue(result)
    }

}