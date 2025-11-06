package com.example.myapplication

import android.content.Context
import android.os.Environment
import com.example.myapplication.utility.FileRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.unmockkAll
import junit.framework.TestCase
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.io.path.createTempDirectory

class FileRepositoryTest {
    private lateinit var fileRepository: FileRepository
    private lateinit var mockContext: Context
    private lateinit var mockFilesDir: File
    private lateinit var mockOkHttpClient: OkHttpClient
    private lateinit var mockCall: Call

    @Before
    // similar to the before in js test with the whole mocha, chai, supertest, sinon
    fun setUp() {
        mockContext = mockk()
        val tempPath = createTempDirectory("test")
        mockFilesDir = tempPath.toFile()

        every { mockContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) } returns mockFilesDir
        fileRepository = FileRepository(mockContext)
    }

    @After
    // the sinon to reset
    fun tearDown() {
        mockFilesDir.deleteRecursively()
        unmockkAll()
    }

    @Test
    fun createFileTest() {

        val file = fileRepository.createFile("testDir", "testFile.txt")

        TestCase.assertTrue(file.parentFile.exists())
        TestCase.assertEquals("testFile.txt", file.name)
        TestCase.assertEquals(
            File(mockFilesDir, "testDir/testFile.txt").absolutePath,
            file.absolutePath
        )
    }

    @Test
    fun listDirectoryContentsTest() {
        val dir = File(mockFilesDir, "myDir")
        dir.mkdirs()
        val file1 = File(dir, "file1.txt").apply { createNewFile() }
        val file2 = File(dir, "file2.txt").apply { createNewFile() }

        val contents = fileRepository.listDirectoryContents("myDir")

        TestCase.assertEquals(2, contents.size)
        TestCase.assertTrue(contents.containsAll(listOf("file1.txt", "file2.txt")))
    }

    @Test
    fun downloadFileTest() {
        // Mock OkHttp
        // reference: https://medium.com/%40anna972606/kotlin-unit-testing-with-mockk-4bd9c256f468
        // reference for the mock response: https://rommansabbir.com/android-mock-response-with-retrofit-okhttp
        val mockClient = mockk<OkHttpClient>()
        val mockCall = mockk<Call>()
        val mockResponseBody = mockk<ResponseBody>()
        val mockResponse = Response.Builder()
            .request(Request.Builder().url("http://test").build())
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(mockResponseBody)
            .build()

        every { mockClient.newCall(any()).execute() } returns mockResponse
        every { mockResponseBody.byteStream() } returns "hello".byteInputStream()

        val file = File(mockFilesDir, "downloaded.txt")
        val repository = object : FileRepository(mockContext) {
            override fun downloadFile(url: String, file: File): Boolean {
                val request = Request.Builder().url(url).build()
                val response = mockClient.newCall(request).execute()
                response.body!!.byteStream().use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                return true
            }
        }
        val result = repository.downloadFile("http://test", file)
        TestCase.assertTrue(result)
        TestCase.assertEquals("hello", file.readText())
    }

    @Test
    fun createFile_DirectoryAlreadyExists_PositiveTest() {
        // Create directory in advance
        File(mockFilesDir, "existingDir").mkdirs()

        val file = fileRepository.createFile("existingDir", "testFile.txt")

        TestCase.assertTrue(file.parentFile.exists())
        TestCase.assertEquals("testFile.txt", file.name)
    }

    @Test
    fun listDirectoryContents_EmptyDirectory_PositiveTest() {
        val contents = fileRepository.listDirectoryContents("nonExistentDir")

        // check if dir is empty
        TestCase.assertEquals(0, contents.size)
        TestCase.assertTrue(contents.isEmpty())
    }

    @Test
    fun listDirectoryContents_NonExistentDirectory_PositiveTest() {
        val contents = fileRepository.listDirectoryContents("doesNotExist")

        TestCase.assertEquals(0, contents.size)
    }



    @Test
    fun downloadFile_FailResponse_FailTest() {
        val mockClient = mockk<OkHttpClient>()
        val mockCall = mockk<Call>()
        val mockResponse = Response.Builder()
            .request(Request.Builder().url("http://test").build())
            .protocol(Protocol.HTTP_1_1)
            .code(404)
            .message("Not Found")
            .body(null)
            .build()

        every { mockClient.newCall(any()) } returns mockCall
        every { mockCall.execute() } returns mockResponse

        val file = File(mockFilesDir, "downloaded.txt")
        val repository = object : FileRepository(mockContext) {
            override fun downloadFile(url: String, file: File): Boolean {
                val request = Request.Builder().url(url).build()
                val response = mockClient.newCall(request).execute()

                if (!response.isSuccessful || response.body == null) return false

                response.body!!.byteStream().use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                return true
            }
        }

        val result = repository.downloadFile("http://test", file)
        TestCase.assertFalse(result)
    }

    @Test
    fun deleteDirectoryContents_WithFiles_PositiveTest() {
        // Create directory with files
        val dir = File(mockFilesDir, "deleteDir")
        dir.mkdirs()
        val file1 = File(dir, "file1.txt").apply {
            createNewFile()
            writeText("content1")
        }
        val file2 = File(dir, "file2.txt").apply {
            createNewFile()
            writeText("content2")
        }

        TestCase.assertTrue(file1.exists())
        TestCase.assertTrue(file2.exists())

        fileRepository.deleteDirectoryContents("deleteDir")
        // delete files
        TestCase.assertFalse(file1.exists())
        TestCase.assertFalse(file2.exists())
        // directory exists
        TestCase.assertTrue(dir.exists())
    }


    @Test
    fun deleteDirectoryContents_EmptyDirectory_PositiveTest() {
        val dir = File(mockFilesDir, "emptyDir")
        dir.mkdirs()

        fileRepository.deleteDirectoryContents("emptyDir")

        TestCase.assertTrue(dir.exists())
    }

    @Test
    fun copyStream_CopiesDataCorrectlyTest() {
        val inputStream = "Hello World".byteInputStream()
        val outputFile = File(mockFilesDir, "output.txt")

        FileOutputStream(outputFile).use { outputStream ->
            fileRepository.copyStream(inputStream, outputStream)
        }

        TestCase.assertEquals("Hello World", outputFile.readText())
    }


    @Test
    fun downloadFile_ThrowsIOException_Test() {
        val mockClient = mockk<OkHttpClient>()
        val mockCall = mockk<Call>()

        every { mockClient.newCall(any()) } returns mockCall
        every { mockCall.execute() } throws IOException("Network error")

        val file = File(mockFilesDir, "downloaded.txt")
        val repository = object : FileRepository(mockContext) {
            override fun downloadFile(url: String, file: File): Boolean {
                return try {
                    val request = Request.Builder().url(url).build()
                    val response = mockClient.newCall(request).execute()

                    if (!response.isSuccessful || response.body == null) return false

                    response.body!!.byteStream().use { input ->
                        file.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    true
                } catch (e: IOException) {
                    e.printStackTrace()
                    false
                }
            }
        }

        val result = repository.downloadFile("http://test", file)
        TestCase.assertFalse(result)
    }


    @Test
    fun downloadFile_SuccessfulResponseNullBody_FalseTest() {
        val mockClient = mockk<OkHttpClient>()
        val mockCall = mockk<Call>()
        val mockResponse = Response.Builder()
            .request(Request.Builder().url("http://test").build())
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(null)
            .build()

        every { mockClient.newCall(any()) } returns mockCall
        every { mockCall.execute() } returns mockResponse

        val file = File(mockFilesDir, "downloaded.txt")
        val repository = object : FileRepository(mockContext) {
            override fun downloadFile(url: String, file: File): Boolean {
                val request = Request.Builder().url(url).build()
                val response = mockClient.newCall(request).execute()

                if (!response.isSuccessful || response.body == null) return false

                response.body!!.byteStream().use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                return true
            }
        }

        val result = repository.downloadFile("http://test", file)
        TestCase.assertFalse(result)
    }

    @Test
    fun downloadFile_Success_ReturnsTrueTest() {
        // Mock the actual OkHttpClient behavior
        val mockClient = mockk<OkHttpClient>()
        val mockCall = mockk<Call>()
        val mockResponseBody = mockk<ResponseBody>()
        val mockResponse = Response.Builder()
            .request(Request.Builder().url("http://test").build())
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(mockResponseBody)
            .build()

        mockkConstructor(OkHttpClient::class)
        every { anyConstructed<OkHttpClient>().newCall(any()) } returns mockCall
        every { mockCall.execute() } returns mockResponse
        every { mockResponseBody.byteStream() } returns "hello".byteInputStream()

        val file = File(mockFilesDir, "downloaded.txt")


        val result = fileRepository.downloadFile("http://test", file)

        TestCase.assertTrue(result)
        TestCase.assertEquals("hello", file.readText())
    }

    @Test
    fun downloadFile_IOException_ReturnsFalseTest() {

        mockkConstructor(OkHttpClient::class)
        every { anyConstructed<OkHttpClient>().newCall(any()) } throws IOException("Network error")

        val file = File(mockFilesDir, "downloaded.txt")
        val result = fileRepository.downloadFile("http://test", file)

        TestCase.assertFalse(result)
    }

    @Test
    fun downloadFile_UnsuccessfulResponse_ReturnsFalseTest() {
        val mockClient = mockk<OkHttpClient>()
        val mockCall = mockk<Call>()
        val mockResponse = Response.Builder()
            .request(Request.Builder().url("http://test").build())
            .protocol(Protocol.HTTP_1_1)
            .code(404)
            .message("Not Found")
            .body(null)
            .build()

        mockkConstructor(OkHttpClient::class)
        every { anyConstructed<OkHttpClient>().newCall(any()) } returns mockCall
        every { mockCall.execute() } returns mockResponse

        val file = File(mockFilesDir, "downloaded.txt")

        val result = fileRepository.downloadFile("http://test", file)

        TestCase.assertFalse(result)
    }

    @Test
    fun downloadFile_SuccessfulButNullBody_FalseTest() {
        val mockClient = mockk<OkHttpClient>()
        val mockCall = mockk<Call>()
        val mockResponse = Response.Builder()
            .request(Request.Builder().url("http://test").build())
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(null)
            .build()

        mockkConstructor(OkHttpClient::class)
        every { anyConstructed<OkHttpClient>().newCall(any()) } returns mockCall
        every { mockCall.execute() } returns mockResponse

        val file = File(mockFilesDir, "downloaded.txt")
        val result = fileRepository.downloadFile("http://test", file)

        TestCase.assertFalse(result)
    }


}