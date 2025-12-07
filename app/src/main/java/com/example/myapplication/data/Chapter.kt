package com.example.myapplication.data

import androidx.room.ColumnInfo
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Entity
import org.jsoup.nodes.Range.Position

@Entity(
    tableName = "chapter",
    foreignKeys = [ForeignKey(
        entity = Book::class,
        parentColumns = ["bookId"],
        childColumns = ["bookId"],
        onDelete = ForeignKey.CASCADE
    )])
class Chapter {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "chapterId")
    var chapterId: Long = 0L

    @ColumnInfo(name = "bookId")
    var bookId: Long = 0L

    @ColumnInfo(name = "chapterName")
    var chapterName: String = ""

    @ColumnInfo(name = "chapterContent")
    var chapterContent: String = ""

    @ColumnInfo(name = "lastAccessedLocation")
    var lastAccessedLocation: Int = 0

    @ColumnInfo(name = "lastSentenceRead")
    var lastSentenceRead: Int = 0

    constructor()

    constructor(bookId: Long, chapterName: String, chapterContent: String, lastAccessedLocation: Int, lastSentenceRead: Int){
        this.bookId = bookId
        this.chapterName = chapterName
        this.chapterContent = chapterContent
        this.lastAccessedLocation = lastAccessedLocation
        this.lastSentenceRead = lastSentenceRead
    }
}