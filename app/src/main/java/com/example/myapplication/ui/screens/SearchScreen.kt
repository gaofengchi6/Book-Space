package com.example.myapplication.ui.screens

import android.app.Activity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.example.myapplication.BookViewModel
import com.example.myapplication.R
import com.example.myapplication.SearchViewModel
import com.example.myapplication.data.Chapter
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.ui.navigation.AdaptNavigationBar
import com.example.myapplication.models.SearchData
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel


/***
 * This is the screen for the search screen of our app
 * @param bookViewModel An instance of our bookviewmodel to manage the download
 * @param navController Our navigation controller to handle destinations navigation
 * @param navBar List that represent the items inside of the adapt navbar
 */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun SearchScreen(navController: NavController, bookViewModel: BookViewModel = hiltViewModel(), searchViewModel: SearchViewModel = hiltViewModel(), navBar: List<NavBarButton>) {
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current
    val windowSize = calculateWindowSizeClass(context as Activity)
    val book = bookViewModel.currentBook

    var chaptersWithContent by remember { mutableStateOf<List<Chapter>>(emptyList()) }

    val searchResults by searchViewModel.searchResults.collectAsState()

    // handle selected book
    LaunchedEffect(book) {
        if (book != null) {

            val chapters = bookViewModel.getChaptersForBook(book.bookId)

            chaptersWithContent = withContext(Dispatchers.IO) {
                bookViewModel.loadAllChapterContents(chapters)
            }

        } else {
            chaptersWithContent  = emptyList()
        }
    }


    // handle the query
    LaunchedEffect(searchQuery, chaptersWithContent ) {
        if (searchQuery.isNotBlank() && chaptersWithContent .isNotEmpty()) {
            searchViewModel.search(searchQuery, chaptersWithContent )
        } else {
            searchViewModel.search("", emptyList())
        }
    }

    Scaffold(
        bottomBar = {
            AdaptNavigationBar(navController, navBar, windowSize.widthSizeClass)
        }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.small))
                .fillMaxHeight()
        ) {
            SearchScreenContent(
                searchQuery = searchQuery,
                onQueryChange = { searchQuery = it },
                results = searchResults,
                navController = navController,
                bookViewModel = bookViewModel,
                searchViewModel = searchViewModel,
            )

        }
    }
}


@Composable
fun SearchScreenContent(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    results: List<SearchData>,
    navController: NavController,
    bookViewModel: BookViewModel,
    searchViewModel: SearchViewModel
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .padding(dimensionResource(R.dimen.small))
            .fillMaxHeight()
            // this is for test
            .testTag("searchContentTest")
    ) {
        Text(
            text = stringResource(R.string.search_word),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        SearchInputField(searchQuery, onQueryChange)

        if (searchQuery.isNotBlank()) {
            if (results.isEmpty()) {
                Text(stringResource(R.string.no_results_found, searchQuery))
            } else {

                LazyColumn{
                    items(results) { searchData ->
                        SearchResultItem(
                            searchData = searchData,
                            onSearchClick = {
                                handleSearchResultClick(
                                    searchData = searchData,
                                    searchQuery = searchQuery,
                                    bookViewModel = bookViewModel,
                                    searchViewModel = searchViewModel,
                                    navController = navController
                                )
                            }
                        )
                    }
                }
            }

        }else{
            Text(stringResource(R.string.msg_search))
        }

    }
}

// the bar that change as we type
@Composable
fun SearchInputField(value: String, onValueChange: (String) -> Unit) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.small))
            // this is for testing
            .testTag("searchInputTest")
    )
}

// handle the navigation to the content we want
fun handleSearchResultClick(
    searchData: SearchData,
    searchQuery: String,
    bookViewModel: BookViewModel,
    searchViewModel: SearchViewModel,
    navController: NavController
) {

    val allResults = searchViewModel.searchResults.value
    val resultsInSameChapter = allResults.filter { result ->
        result.chapterId == searchData.chapterId
    }

    val occurrenceNumber = resultsInSameChapter.indexOfFirst { result ->
        result.index == searchData.index
    }

    bookViewModel.selectChapterWithSearch(
        chapterId = searchData.chapterId,
        searchQuery = searchQuery,
        characterIndex = occurrenceNumber.coerceAtLeast(0)
    )
    navController.navigate("reading")
}

// A result item that contains a match with the query
// when clicked on send to the chapter
@Composable
fun SearchResultItem(
    searchData: SearchData,
    onSearchClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSearchClick)
            .padding(dimensionResource(R.dimen.small))
    ) {
        Text(
            text = searchData.chapterTitle,
            style = MaterialTheme.typography.titleMedium
        )

        val highlightedText = createHighlightText(searchData.snippet)
        Text(
            text = highlightedText,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}


// create the highlight
fun createHighlightText(text: String): AnnotatedString {
    return buildAnnotatedString {
        val highlightStartTag = "[start]"
        val highlightEndTag = "[end]"

        var currentIndex = 0

        while (true) {
            val highlightStart = text.indexOf(highlightStartTag, currentIndex)

            // No more highlights, add remaining text
            if (highlightStart == -1) {
                append(text.substring(currentIndex))
                break
            }

            // Add text before highlight
            append(text.substring(currentIndex, highlightStart))

            val highlightEnd = text.indexOf(highlightEndTag, highlightStart)
            // if indexof return -1, no more matching text so return the rest of test
            if (highlightEnd == -1){
                append(text.substring(highlightStart + highlightStartTag.length))
                break
            }

            // reach the index start of the queried word
            val highlightedText = text.substring(
                highlightStart  + highlightStartTag.length,
                highlightEnd
            )

            // for the background highlight
            withStyle(
                style = SpanStyle(
                    background = Color.Yellow,
                    color = Color.Black
                )
            ) {
                append(highlightedText)
            }

            currentIndex = highlightEnd + highlightEndTag.length
        }
    }
}