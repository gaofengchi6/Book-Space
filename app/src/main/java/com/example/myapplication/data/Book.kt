package com.example.myapplication.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "book")
class Book {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "bookId")
    var bookId: Long = 0L

    @ColumnInfo(name = "title")
    var title: String = ""

    @ColumnInfo(name = "authorName")
    var authorName: String = ""

    @ColumnInfo(name = "bookCover")
    var bookCover: String = ""

    @ColumnInfo(name = "lastAccessed")
    var lastAccessed: String = ""

    @ColumnInfo(name = "storageURL")
    var storageURL: String = ""

    @ColumnInfo(name = "sourceURL")
    var sourceURL: String = ""

    constructor()

    constructor(title: String,
                authorName: String,
                bookCover: String,
                lastAccessed: String,
                storageURL: String,
                sourceURL: String
    ){
        this.title = title
        this.authorName = authorName
        this.bookCover = bookCover
        this.lastAccessed = lastAccessed
        this.storageURL = storageURL
        this.sourceURL = sourceURL
    }
}