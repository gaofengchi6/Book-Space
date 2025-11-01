package com.example.myapplication.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
class Books {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "bookId")
    var bookId: Int = 0

    @ColumnInfo(name = "title")
    var title: String = ""

    @ColumnInfo(name = "authorName")
    var authorName: String = ""

    @ColumnInfo(name = "bookCover")
    var bookCover: String = ""

    @ColumnInfo(name = "lastAccessed")
    var lastAccessed: String = ""

    constructor()
    constructor(title: String, authorName: String, bookCover: String, lastAccessed: String){
        this.title = title
        this.authorName = authorName
        this.bookCover = bookCover
        this.lastAccessed = lastAccessed
    }
}