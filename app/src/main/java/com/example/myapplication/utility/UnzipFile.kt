package com.example.myapplication.utility
import java.io.*
import java.util.zip.ZipFile

// a helper to unzip file
// Based on: https://mkyong.com/kotlin/how-to-compress-and-decompress-zip-file-in-kotlin/
// MIT license


import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

// Function to unzip a ZIP file to a specified destination directory
fun unzip(zipFilePath: String, destDir: String) {

    val destDirFile = File(destDir).canonicalFile // Resolve the destination folder path securely

    ZipInputStream(BufferedInputStream(FileInputStream(zipFilePath))).use { zis ->
        var entry = zis.nextEntry
        while (entry != null) {

            val newFile = File(destDirFile, entry.name).canonicalFile

            // Prevent Zip Slip: Ensure the newFile is within the intended directory
            if (!newFile.toPath().startsWith(destDirFile.toPath())) {
                throw SecurityException("Blocked Zip Slip attack attempt: ${entry.name}")
            }

            if (entry.isDirectory) {
                newFile.mkdirs()
            } else {
                newFile.parentFile.mkdirs()
                FileOutputStream(newFile).use { fos -> zis.copyTo(fos) }
            }
            zis.closeEntry()
            entry = zis.nextEntry
        }
    }
}

