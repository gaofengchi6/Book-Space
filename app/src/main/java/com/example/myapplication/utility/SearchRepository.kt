package com.example.myapplication.utility

import com.example.myapplication.data.Chapter
import com.example.myapplication.models.SearchData
import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

class SearchRepository @Inject constructor(){

    // Based on the given query
    // get all chapters available from book and search in them for the query
    suspend fun searchQuery(chapters: List<Chapter>, query:String): List<SearchData>{
        // tempo until i find a way to not make it crash
        if (query.length < 2) {
            return emptyList()
        }

        return withContext(Dispatchers.Default) {
            chapters.forEachIndexed { index, chapter ->
            }
            chapters.flatMap {chapter -> searchQueryChapter(chapter, query)}
        }
    }

    //  create the list of all matching instances inside a chapter and return it
    fun searchQueryChapter(chapter: Chapter, query: String): List<SearchData> {
        val matches = findMatchesInstance(chapter.chapterContent, query)


        return matches.map { index ->
            SearchData(
                chapterId = chapter.chapterId,
                chapterTitle = chapter.chapterName,
                snippet = createSnippet(chapter.chapterContent, query, index),
                matchIndex = getSnippetMatchIndex(index),
                index = index
            )
        }
    }

    // get instances of where it appears
    fun findMatchesInstance(text: String, query: String): List<Int> {
        val matches = mutableListOf<Int>()
        var index = text.indexOf(query, ignoreCase = true)

        while (index >= 0) {
            matches.add(index)
            index = text.indexOf(query, index + 1, ignoreCase = true)
        }

        return matches
    }

    // create a snippet to display on screen
    fun createSnippet(text: String, query: String, index: Int): String {
        val startText = maxOf(0, index - 30)
        val endText = minOf(text.length, index + query.length + 90)
        return text.substring(startText, endText)
    }

    // get the index of where the text is
    fun getSnippetMatchIndex(index: Int): Int {
        val start = maxOf(0, index - 30)
        return index - start
    }


}