package com.example.myapplication.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database (entities = [(Book::class)], version = 1)
abstract class BookRoomDatabase: RoomDatabase() {
    abstract fun bookDao(): BookDao
    companion object{
        private var INSTANCE: BookRoomDatabase? = null
        fun getInstance(context: Context): BookRoomDatabase{
            synchronized(this){
                var instance = INSTANCE
                if(instance == null){
                    instance = Room.databaseBuilder(
                        context.applicationContext,
                        BookRoomDatabase::class.java,
                        "book_database"
                    ).build()
                    INSTANCE = instance
                }
                return instance
            }
        }
    }
}