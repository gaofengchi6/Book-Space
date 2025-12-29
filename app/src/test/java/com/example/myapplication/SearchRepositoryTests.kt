package com.example.myapplication

import com.example.myapplication.utility.SearchRepository
import com.example.myapplication.data.Chapter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.test.runTest

class SearchRepositoryTests {
    private lateinit var searchRepository: SearchRepository

    @Before
    fun setup() {
        searchRepository = SearchRepository()
    }

    // the searchquery function find us every instance of the queried word in various chapters
    @Test
    fun searchQuery_findMatchingQueryInChapters() = runTest {
        val chapters = listOf(
            Chapter(bookId = 1, chapterName = "Chapter 1", chapterContent = "The grey cat and the lazy fox", lastAccessedLocation = 0, 0),
            Chapter(bookId = 1, chapterName = "Chapter 2", chapterContent = "A lazy dog sleeps all day", lastAccessedLocation = 0, 0)
        )

        val query = "lazy"

        val result = searchRepository.searchQuery(chapters, query)

        assertEquals(2, result.size)
        assertTrue(result.all { it.chapterTitle.contains("Chapter") })
    }

    // find the the number of time the query happen and give index back
    @Test
    fun findMatchesInstance_FindAllOccurences() {
        val text = "hello hello hello"
        val result = searchRepository.findMatchesInstance(text, "hello")
        assertEquals(listOf(0, 6, 12), result)
    }

    // create a snippet for the a search result and highlight the query word in it
    @Test
    fun createSnippet_createCorrectHighlight() {
        val text = "This is a test string for testing"
        val query = "test"
        val matchIndex = 10

        val result = searchRepository.createSnippet(text, query, matchIndex)

        assertTrue(result.contains("[start]test[end]"))
        assertTrue(result.length > query.length)
    }

    // the getSnippetMatchIndex function gives us back the correct index where the word is found
    @Test
    fun getSnippetMatchIndex_returnCorrectIndex() {
        assertEquals(0, searchRepository.getSnippetMatchIndex(0))
        assertEquals(30, searchRepository.getSnippetMatchIndex(100))
        assertEquals(15, searchRepository.getSnippetMatchIndex(15))
    }

    // if query word not found --> return empty list
    @Test
    fun searchQuery_returnEmptyList() = runTest {
        val chapters = listOf(
            Chapter(bookId = 1, chapterName = "Chapter 1", chapterContent = "The grey cat and the lazy fox", lastAccessedLocation = 0, 0),
            Chapter(bookId = 1, chapterName = "Chapter 2", chapterContent = "A lazy dog sleeps all day", lastAccessedLocation = 0, 0)
        )
        val result = searchRepository.searchQuery(chapters, "a")
        assertTrue(result.isEmpty())
    }

    // for when the query is less than 2 letters
    @Test
    fun searchQuery_returnEmptyWhenShortQuery() = runTest {
        val chapters = listOf(
            Chapter(bookId = 1L, chapterName = "Test", chapterContent = "Some content", lastAccessedLocation = 0, 0)
        )
        val result = searchRepository.searchQuery(chapters, "a")
        assertTrue(result.isEmpty())
    }


}