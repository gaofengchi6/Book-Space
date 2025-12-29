package com.example.myapplication.utility

import java.io.File

fun findCoverImage(extractedDir: File): String? {
    // Check images directory first
    val imagesDir = File(extractedDir, "images")
    val coverFromImages = findCoverInDirectory(imagesDir)
    if (coverFromImages != null) {
        return coverFromImages
    }
    // check the parent (extracted) directory
    val coverFromParent = findCoverInDirectory(extractedDir)
    if (coverFromParent != null) {
        return coverFromParent
    }
    return null
}

private fun findCoverInDirectory(directory: File): String? {
    if (!directory.exists() || !directory.isDirectory) return null
    val imageFiles = directory.listFiles()?.filter { file ->
        file.isFile && file.extension.lowercase() in listOf("jpg", "jpeg", "png", "webp")
    } ?: return null
    // First, look for files with "cover" in the name
    val coverFile = imageFiles.firstOrNull { file ->
        file.nameWithoutExtension.contains("cover", ignoreCase = true)
    }
    if (coverFile != null) {
        return coverFile.absolutePath
    }
    // Fallback to first image if no cover found
    return imageFiles.firstOrNull()?.absolutePath
}