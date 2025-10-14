package com.example.myapplication.models

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val coverImageUrl: String,
    var lastAccessed: String,
    val chapters: List<Chapter> = emptyList(),
    val totalPages: Int = 0,
    val currentPage: Int = 0
)

data class Chapter(
    val id: String,
    val title: String,
    val content: String,
    val pageNumber: Int = 0
)
