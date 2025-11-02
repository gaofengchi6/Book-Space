package com.example.myapplication.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database (entities = [Book::class, Chapter::class], version = 1)
abstract class ChapterRoomDatabase: RoomDatabase() {
    abstract fun chapterDao(): ChapterDao
    companion object{
        private var INSTACE: ChapterRoomDatabase? = null
        fun getInstance(context: Context): ChapterRoomDatabase{
            synchronized(this){
                var instance = INSTACE
                if(instance == null){
                    instance = Room.databaseBuilder(
                        context.applicationContext,
                        ChapterRoomDatabase::class.java,
                        "chapter_database"
                    ).build()
                    INSTACE = instance
                }
                return instance
            }
        }
    }
}