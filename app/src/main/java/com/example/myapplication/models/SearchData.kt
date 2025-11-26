package com.example.myapplication.models


// what we are searching for
data class SearchData(
    val chapterId: String,
    val chapterTitle: String,
    val snippet: String,
    val index: Int
)