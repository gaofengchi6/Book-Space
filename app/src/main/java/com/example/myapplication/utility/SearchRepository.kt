package com.example.myapplication.utility

import com.example.myapplication.data.Chapter
import com.example.myapplication.models.SearchData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

class SearchRepository{

    suspend fun searchQuery(chapters: List<Chapter>, query:String): List<SearchData>{
        return withContext(Dispatchers.Default) {
            chapters.flatMap {chapter -> SearchQueryChapter(chapter, query)}
        }
    }

    fun SearchQueryChapter(chapter: Chapter, query: String): List<SearchData> {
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


    fun findMatchesInstance(text: String, query: String): List<Int> {
        val matches = mutableListOf<Int>()
        var index = text.indexOf(query, ignoreCase = true)

        while (index >= 0) {
            matches.add(index)
            index = text.indexOf(query, index + 1, ignoreCase = true)
        }

        return matches
    }


    fun createSnippet(text: String, query: String, index: Int): String {
        val startText = maxOf(0, index - 60)
        val endText = minOf(text.length, index + query.length + 140)
        return text.substring(startText, endText)
    }


    fun getSnippetMatchIndex(index: Int): Int {
        val start = maxOf(0, index - 60)
        return index - start
    }


}