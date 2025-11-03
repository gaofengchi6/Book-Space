package com.example.myapplication

import com.example.myapplication.utility.UnzipUtils
import junit.framework.TestCase
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.io.path.createTempDirectory

class UnzipTest {
    private lateinit var tempDir: File
    private lateinit var tempZip: File

    @Before
    fun setUp() {
        tempDir = Files.createTempDirectory("unzipFileTest").toFile()
        val tempZipPath = Files.createTempFile("testZip", ".zip")
        tempZip = tempZipPath.toFile()

        // create the zip file
        ZipOutputStream(FileOutputStream(tempZip)).use { zipOut ->
            // file at root
            val entry = ZipEntry("file1.txt")
            zipOut.putNextEntry(entry)
            zipOut.write("Hello".toByteArray())
            zipOut.closeEntry()

            // directory
            val dirEntry = ZipEntry("test/")
            zipOut.putNextEntry(dirEntry)
            zipOut.closeEntry()

            // nested file inside directory
            val nestedFile = ZipEntry("test/nested.txt")
            zipOut.putNextEntry(nestedFile)
            zipOut.write("Nested File".toByteArray())
            zipOut.closeEntry()
        }
    }

    @After
    fun tearDown() {
        tempDir.deleteRecursively()
        tempZip.delete()
    }

    @Test
    // unzip files and create necessary folders + files
    fun unzipFilesTest() {
        // call the unzip function
        UnzipUtils.unzip(tempZip, tempDir.absolutePath)

        val rootFile = File(tempDir, "file1.txt")
        val nestedDir = File(tempDir, "test")
        val nestedFile = File(tempDir, "test/nested.txt")

        // check existence of folders
        TestCase.assertTrue(rootFile.exists())
        TestCase.assertTrue(nestedDir.exists())
        TestCase.assertTrue(nestedDir.isDirectory)
        TestCase.assertTrue(nestedFile.exists())

        // file context check
        TestCase.assertEquals("Hello", rootFile.readText())
        TestCase.assertEquals("Nested File", nestedFile.readText())
    }

    // get exception if not a zip file
    @Test(expected = java.io.IOException::class)
    fun unzip_notZipFile_ExceptionTest() {
        val notZip = Files.createTempFile("TextFile", ".txt").toFile()
        notZip.writeText("I am not a zip")
        UnzipUtils.unzip(notZip, tempDir.absolutePath)
    }

}