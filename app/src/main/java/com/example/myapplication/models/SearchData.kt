package com.example.myapplication.models


// what we are searching for
data class SearchData(
    val chapterId: Long,
    val chapterTitle: String,
    val snippet: String,
    val matchIndex: Int,
    val index: Int
)