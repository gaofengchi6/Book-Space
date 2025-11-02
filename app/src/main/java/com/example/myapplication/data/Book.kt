package com.example.myapplication.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "book")
class Book {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "bookId")
    var bookId: Int = 0

    @ColumnInfo(name = "title")
    var title: String = ""

    @ColumnInfo(name = "authorName")
    var author: String = ""

    @ColumnInfo(name = "bookCover")
    var coverImageUrl: String = ""

    @ColumnInfo(name = "lastAccessed")
    var lastAccessed: String = ""

    constructor()
    constructor(title: String, author: String, coverImageUrl: String, lastAccessed: String){
        this.title = title
        this.author = author
        this.coverImageUrl = coverImageUrl
        this.lastAccessed = lastAccessed
    }
}