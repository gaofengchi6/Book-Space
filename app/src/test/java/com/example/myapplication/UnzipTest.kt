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

    @Test
    fun unzip_EmptyZipFile_ExceptionTest() {
        val emptyZip = Files.createTempFile("empty", ".zip").toFile()

        // Create an empty zip file
        ZipOutputStream(FileOutputStream(emptyZip)).use { /* empty */ }

        // if ok --> no exception
        UnzipUtils.unzip(emptyZip, tempDir.absolutePath)

        // directory exists, but no files inside
        TestCase.assertTrue(tempDir.exists())
        TestCase.assertTrue(tempDir.listFiles()?.isEmpty() != false)

        emptyZip.delete()
    }

    @Test
    fun unzip_DirectoryAlreadyExists_PositiveTest() {
        // Create the directory structure in advance
        val testDir = File(tempDir, "test")
        testDir.mkdirs()

        // call the unzip function --> no exception if ok
        UnzipUtils.unzip(tempZip, tempDir.absolutePath)

        val rootFile = File(tempDir, "file1.txt")
        val nestedFile = File(tempDir, "test/nested.txt")

        TestCase.assertTrue(rootFile.exists())
        TestCase.assertTrue(nestedFile.exists())
    }

    @Test
    fun unzip_DeepNested_CreatesParentDirsTest() {
        // Create a zip with deep nested structure
        val deepZip = Files.createTempFile("deepZip", ".zip").toFile()

        ZipOutputStream(FileOutputStream(deepZip)).use { zipOut ->
            val deepEntry = ZipEntry("test/deep/nested/structure/file.txt")
            zipOut.putNextEntry(deepEntry)
            zipOut.write("Deep file content".toByteArray())
            zipOut.closeEntry()
        }

        UnzipUtils.unzip(deepZip, tempDir.absolutePath)

        val deepFile = File(tempDir, "test/deep/nested/structure/file.txt")

        TestCase.assertTrue(deepFile.exists())
        TestCase.assertEquals("Deep file content", deepFile.readText())

        deepZip.delete()
    }

    @Test
    fun unzip_LargeFile_positiveTest() {
        val largeZip = Files.createTempFile("large", ".zip").toFile()
        // big file
        val largeContent = "A".repeat(10000)

        ZipOutputStream(FileOutputStream(largeZip)).use { zipOut ->
            val entry = ZipEntry("largefile.txt")
            zipOut.putNextEntry(entry)
            zipOut.write(largeContent.toByteArray())
            zipOut.closeEntry()
        }

        UnzipUtils.unzip(largeZip, tempDir.absolutePath)

        val largeFile = File(tempDir, "largefile.txt")

        TestCase.assertTrue(largeFile.exists())
        TestCase.assertEquals(largeContent, largeFile.readText())
        TestCase.assertEquals(10000, largeFile.readText().length)

        largeZip.delete()
    }

    @Test
    fun unzip_DestinationNotExists_CreatesDirectoryTest() {
        val nonExistentDir = File(tempDir, "nonexistent/subdir/deep/path")

        // Directory should not exist initially
        TestCase.assertFalse(nonExistentDir.exists())

        // test mkdir
        UnzipUtils.unzip(tempZip, nonExistentDir.absolutePath)

        val rootFile = File(nonExistentDir, "file1.txt")
        TestCase.assertTrue(nonExistentDir.exists())
        TestCase.assertTrue(rootFile.exists())
    }

    @Test
    fun unzip_DestinationAlreadyExists_NoMkdirsTest() {
        // Create destination in advance
        val existingDir = File(tempDir, "existing").apply { mkdirs() }
        UnzipUtils.unzip(tempZip, existingDir.absolutePath)

        val rootFile = File(existingDir, "file1.txt")
        TestCase.assertTrue(rootFile.exists())
    }

}