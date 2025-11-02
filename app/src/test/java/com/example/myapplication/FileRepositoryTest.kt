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
}