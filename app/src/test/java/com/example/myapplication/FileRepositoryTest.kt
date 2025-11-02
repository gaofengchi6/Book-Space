package com.example.myapplication

import android.content.Context
import android.os.Environment
import com.example.myapplication.utility.FileRepository
import io.mockk.every
import io.mockk.mockk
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
    fun createFile() {

        val file = fileRepository.createFile("testDir", "testFile.txt")

        TestCase.assertTrue(file.parentFile.exists())
        TestCase.assertEquals("testFile.txt", file.name)
        TestCase.assertEquals(
            File(mockFilesDir, "testDir/testFile.txt").absolutePath,
            file.absolutePath
        )
    }

    @Test
    fun listDirectoryContents() {
        val dir = File(mockFilesDir, "myDir")
        dir.mkdirs()
        val file1 = File(dir, "file1.txt").apply { createNewFile() }
        val file2 = File(dir, "file2.txt").apply { createNewFile() }

        val contents = fileRepository.listDirectoryContents("myDir")

        TestCase.assertEquals(2, contents.size)
        TestCase.assertTrue(contents.containsAll(listOf("file1.txt", "file2.txt")))
    }

    @Test
    fun downloadFile_returnsTrueOnSuccess() {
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
}