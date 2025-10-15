package com.example.myapplication.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.myapplication.BookViewModel
import com.example.myapplication.models.Chapter

@Composable
fun SearchScreen(navController: NavController, viewModel: BookViewModel) {
    var searchQuery by remember { mutableStateOf("") }
    val book = viewModel.currentBook

    val resultBook = remember(searchQuery, book) {
        if (book == null) {
            emptyList()
        } else {
            val matchingChapters = mutableListOf<Chapter>()

            for (chapter in book.chapters) {
                val matchesTitle = chapter.title.contains(searchQuery, ignoreCase = true)
                val matchesContent = chapter.content.contains(searchQuery, ignoreCase = true)

                if (matchesTitle || matchesContent) {
                    matchingChapters.add(chapter)
                }
            }

            matchingChapters
        }
    }
    SearchScreenContent(
        searchQuery = searchQuery,
        onQueryChange = { searchQuery = it },
        results = resultBook,
        navController = navController,
        viewModel = viewModel
    )
}


@Composable
fun SearchScreenContent(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    results: List<Chapter>,
    navController: NavController,
    viewModel: BookViewModel
) {
    Column {
        SearchInputField(searchQuery, onQueryChange)

    }
}

@Composable
fun SearchInputField(value: String, onValueChange: (String) -> Unit) {
    TextField(
        value = value,
        onValueChange = onValueChange
    )
}





