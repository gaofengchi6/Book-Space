package com.example.myapplication.utility

import java.io.File

fun findCoverImage(extractedDir: File): String? {
    val imagesDir = File(extractedDir, "images")
    if (!imagesDir.exists() || !imagesDir.isDirectory) return null
    val coverFile = imagesDir.listFiles()?.firstOrNull { file ->
        file.nameWithoutExtension.equals("cover", ignoreCase = true) &&
                file.extension.lowercase() in listOf("jpg", "jpeg", "png", "webp")
    }
    if (coverFile != null) {
        return coverFile.absolutePath
    }
    val firstImage = imagesDir.listFiles()?.firstOrNull { file ->
        file.extension.lowercase() in listOf("jpg", "jpeg", "png", "webp")
    }
    return firstImage?.absolutePath
}