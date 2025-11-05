package com.example.myapplication.models
/***
 * Represents a book in the library
 * This class is designed to store book information
 * @property id The book id
 * @property title The title of the book
 * @property authorName The author of the book
 * @property bookCover The url that links to the book cover
 * @property lastAccessed The date of last accessing the book
 */
data class BookData(
    val id: String,
    val title: String,
    val authorName: String,
    val bookCover: String,
    var lastAccessed: String,
    var storageURL: String,
    var sourceURL: String
//    val chapters: List<Chapter> = emptyList(),
)
/***
 * Represents a chapter in the book
 * This class is designed to store chapter information
 * @property id The chapter id
 * @property title The title of the chapter
 * @property content The content of the chapter
 * @property pageNumber The starting page number of the chapter

 */
//
//data class Chapter(
//    val id: String,
//    val title: String,
//    val content: String,
//    val position: Int = 0
//)
