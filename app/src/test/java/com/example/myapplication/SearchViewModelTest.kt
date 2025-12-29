package com.example.myapplication

import com.example.myapplication.data.Chapter
import com.example.myapplication.models.SearchData
import com.example.myapplication.utility.SearchRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private lateinit var viewModel: SearchViewModel
    private lateinit var mockSearchRepository: SearchRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockSearchRepository = mockk()
        viewModel = SearchViewModel(mockSearchRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }


    // searchQuery return matching results to the queired word
    @Test
    fun searchQuery_returnResults() = runTest {
        val chapters = listOf(
            Chapter(bookId = 1, chapterName = "Chapter 1", chapterContent = "Test one", lastAccessedLocation = 0, 0),
            Chapter(bookId = 1, chapterName = "Chapter 2", chapterContent = "Test two", lastAccessedLocation = 0, 0)
        )
        val expectedResults = listOf(
            SearchData(chapterId = 1, chapterTitle = "Chapter 1", snippet = "[start]Test[end] one", matchIndex = 0, index = 0),
            SearchData(chapterId = 2, chapterTitle = "Chapter 2", snippet = "[start]Test[end] two", matchIndex = 0, index = 0)
        )

        coEvery { mockSearchRepository.searchQuery(chapters, "test") } returns expectedResults

        viewModel.search("test", chapters)
        advanceUntilIdle()

        val results = viewModel.searchResults.first()
        assertEquals(2, results.size)
        assertEquals("Chapter 1", results[0].chapterTitle)
        assertEquals("Chapter 2", results[1].chapterTitle)
    }

    // the selected result/bar give us back the correct flow
    @Test
    fun selectResult_returnCorrectFlow() = runTest {
        val testResult = SearchData(
            chapterId = 1L,
            chapterTitle = "Test Chapter",
            snippet = "Test snippet",
            matchIndex = 0,
            index = 0
        )

        viewModel.selectResult(testResult)
        advanceUntilIdle()
        val selected = viewModel.selectedResult.first()
        assertEquals(testResult, selected)
        assertEquals(1L, selected?.chapterId)
        assertEquals("Test Chapter", selected?.chapterTitle)
    }

    // nothing is slected/teh selection is null
    @Test
    fun selectedResult_null() = runTest {
        val selected = viewModel.selectedResult.first()

        assertNull(selected)
    }

    // when found none matching --> return empty list
    @Test
    fun search_returnEmpty() {
        val chapters = listOf(
            Chapter(bookId = 1L, chapterName = "Test", chapterContent = "Content", lastAccessedLocation = 0, 0)
        )

        val initialResults = listOf(
            SearchData(chapterId = 1L, chapterTitle = "Initial", snippet = "Initial", matchIndex = 0, index = 0)
        )
        viewModel.searchResults.value = initialResults

        viewModel.search("", chapters)

        val results = viewModel.searchResults.value
        assertTrue(results.isEmpty())
    }

}