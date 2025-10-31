package com.example.myapplication.utility
import android.R
import android.content.Context
import java.io.File
import com.example.myapplication.utility.FileRepository
import java.io.IOException
import com.example.myapplication.utility.unzip


// to keep the download and storing of book(s)
class BookDownloadRepository(val context: Context) {

    val fileRepo = FileRepository(context);

    fun downloadBook(url: String, nameOfBook: String): Boolean{
        try {
            // create folder and then a zip for that book
            val downloadBookZip = fileRepo.createFile(nameOfBook, "$nameOfBook.zip")

            // download book
            val checkSuccess = fileRepo.downloadFile(url, downloadBookZip)

            if (!checkSuccess){
                throw IOException("Could not download book")
                // catch it and return
            }

            // extract the book in a folder for it
            val extractBookFolder = File(downloadBookZip.parentFile, "extracted")

            // create folder
            // reference: https://stackoverflow.com/questions/58210776/kotlin-how-can-i-create-a-directory-mkdir-is-not-working
            if (!extractBookFolder.exists())
                extractBookFolder.mkdirs()

            // if book is a zip
            if (downloadBookZip.extension == "zip") {
                unzip(
                    zipFilePath = downloadBookZip.absolutePath,
                    destDir = extractBookFolder.absolutePath
                )
            } else {
                // For plain HTML or text file, just copy it to the folder
                downloadBookZip.moveTo(File(extractBookFolder, downloadBookZip.name))
            }

            return true;

        } catch (e: Exception) {
            return false;
        }
    }


    // helper for copying file to a folder
    // and then delete the one in current folder
    fun File.moveTo(target: File): File {
        val result = this.copyTo(target)
        this.delete()
        return result
    }
}