package com.example.myapplication.di

import android.content.Context
import com.example.myapplication.data.Book
import com.example.myapplication.data.BookDao
import com.example.myapplication.data.BookRepository
import com.example.myapplication.data.Chapter
import com.example.myapplication.data.ChapterDao
import com.example.myapplication.data.ChapterRepository
import com.example.myapplication.data.AppRoomDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    // Provides the Room database
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context):
            AppRoomDatabase{
        return AppRoomDatabase.getInstance(context)
    }

    @Provides
    // Provides the Book DAO from the DB
    fun provideBookDao(database: AppRoomDatabase): BookDao{
        return database.bookDao()
    }

    @Provides
    // Provides the Chapter DAO from the DB
    fun provideChapterDao(database: AppRoomDatabase): ChapterDao{
        return database.chapterDao()
    }
}