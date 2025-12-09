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
    // query is the word we are searching for and chapter is the chapter we are looking inside of for the word
    fun searchQueryChapter(chapter: Chapter, query: String): List<SearchData> {
        val matches = findMatchesInstance(chapter.chapterContent, query)

        // return a bunch of SearchData objects which are all instance where the word appeared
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
        var index = 0

        // until our index reach the end of the text
        // go through the logic
        while (index < text.length){
            // search in text for matching query, ignoring cap
            val matchingIndex = text.indexOf(query, index, ignoreCase = true)

            // not match found, break the loop
            if (matchingIndex == -1) {
                break
            }

            matches.add(matchingIndex)

            // continue the search in the
            index = matchingIndex + query.length
        }


        return matches
    }

    // create a snippet to display on screen
    fun createSnippet(text: String, query: String, index: Int): String {
        val startText = maxOf(0, index - 30)
        val endText = minOf(text.length, index + query.length + 90)
        val snippet = text.substring(startText, endText)

        // to create a pattern that will find words matching the query
        val pattern = java.util.regex.Pattern.compile(
            java.util.regex.Pattern.quote(query),
            java.util.regex.Pattern.CASE_INSENSITIVE
        )
        val matchingWord = pattern.matcher(snippet)

        // create highlighted message
        val stringBuilder = StringBuilder()
        var endLine = 0

        // find matches from our snippet
        while (matchingWord.find()) {

            stringBuilder.append(snippet.substring(endLine, matchingWord.start()))

           // find word and create "tag" for highlight
            stringBuilder.append("[start]")
            stringBuilder.append(snippet.substring(matchingWord.start(), matchingWord.end()))
            stringBuilder.append("[end]")

            endLine = matchingWord.end()
        }

        // Add remaining text after match word
        if (endLine < snippet.length) {
            stringBuilder.append(snippet.substring(endLine))
        }

        return stringBuilder.toString()
    }

    // get the index of where the text is
    fun getSnippetMatchIndex(index: Int): Int {
        val start = maxOf(0, index - 30)
        return index - start
    }

}