package com.example.myapplication.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = [Book::class, Chapter::class], version = 2)
abstract class AppRoomDatabase: RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun chapterDao(): ChapterDao

    companion object{
        private var INSTANCE: AppRoomDatabase? = null
        fun getInstance(context: Context): AppRoomDatabase{
            synchronized(this) {
                var instance = INSTANCE
                if (instance == null) {
//                    context.deleteDatabase("books_database")
                    instance = Room.databaseBuilder(
                        context.applicationContext,
                        AppRoomDatabase::class.java,
                        "books_database"
                    ).build()
                    AppRoomDatabase.Companion.INSTANCE = instance
                }
                return instance
            }
        }
    }
}
