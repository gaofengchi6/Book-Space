package com.example.myapplication.di

import android.content.Context
import com.example.myapplication.data.Book
import com.example.myapplication.data.BookDao
import com.example.myapplication.data.BookRoomDatabase
import com.example.myapplication.data.BookRepository
import com.example.myapplication.data.Chapter
import com.example.myapplication.data.ChapterDao
import com.example.myapplication.data.ChapterRoomDatabase
import com.example.myapplication.data.ChapterRepository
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
    @Singleton
    fun provideBookRoomDatabase(@ApplicationContext context: Context):
            BookRoomDatabase{
        return BookRoomDatabase.getInstance(context)
    }

    @Provides
    fun provideBookDao(database: BookRoomDatabase): BookDao{
        return database.bookDao()
    }

    @Provides
    @Singleton
    fun provideChapterRoomDatabase(@ApplicationContext context: Context):
            ChapterRoomDatabase{
        return ChapterRoomDatabase.getInstance(context)
    }

    @Provides
    fun provideChapterDao(database: ChapterRoomDatabase): ChapterDao{
        return database.chapterDao()
    }
}