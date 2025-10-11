package com.example.myapplication.models

data class Book (
    val id: String,
    val title: String,
    val coverImageUrl: String,
    val lastAccessed: String,
    val chapters: List<Chapter>
)

data class Chapter(
    val id: String,
    val title: String,
    val content: String
)

val sampleBooks = listOf(
    Book(
        id = "1",
        title = "The Great Gatsby",
        coverImageUrl = "",
        lastAccessed = "Dec 15, 2024",
        chapters = listOf(
            Chapter("1", "Chapter 1", "Content..."),
            Chapter("2", "Chapter 2", "Content...")
        )
    ),
    Book(
        id = "2",
        title = "To Kill a Mockingbird",
        coverImageUrl = "",
        lastAccessed = "Sept 10, 2025",
        chapters = listOf(
            Chapter("1", "Chapter 1", "Content..."),
            Chapter("2", "Chapter 2", "Content...")
        )
    )
)