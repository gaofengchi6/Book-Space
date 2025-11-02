package com.example.myapplication.screens

import android.app.Activity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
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
//import com.example.myapplication.models.Chapter
import com.example.myapplication.data.Chapter
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.navigation.AdaptNavigationBar
/***
 * This is the screen for the search screen of our app
 * @param bookViewModel An instance of our bookviewmodel to manage the download
 * @param navController Our navigation controller to handle destinations navigation
 * @param navBar List that represent the items inside of the adapt navbar
 */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun SearchScreen(navController: NavController, viewModel: BookViewModel, navBar: List<NavBarButton>) {
//    var searchQuery by remember { mutableStateOf("") }
//    val context = LocalContext.current
//    val windowSize = calculateWindowSizeClass(context as Activity)
//    val book = viewModel.currentBook
//
//    val resultBook = remember(searchQuery, book) {
//        viewModel.searchWordBook(book, searchQuery)
//    }
//
//    Scaffold(
//        bottomBar = {
//            AdaptNavigationBar(navController, navBar, windowSize.widthSizeClass)
//        }
//    ) { innerPadding ->
//        Column(
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Center,
//            modifier = Modifier
//                .padding(innerPadding)
//                .padding(dimensionResource(R.dimen.small))
//                .fillMaxHeight()
//        ) {
//            SearchScreenContent(
//                searchQuery = searchQuery,
//                onQueryChange = { searchQuery = it },
//                results = resultBook,
//                navController = navController,
//                viewModel = viewModel
//            )
//        }
//    }
}


//@Composable
//fun SearchScreenContent(
//    searchQuery: String,
//    onQueryChange: (String) -> Unit,
//    results: List<Chapter>,
//    navController: NavController,
//    viewModel: BookViewModel
//) {
//    Column(
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center,
//        modifier = Modifier
//            .padding(dimensionResource(R.dimen.small))
//            .fillMaxHeight()
//            // this is for test
//            .testTag("searchContentTest")
//    ) {
//        Text(
//            text = stringResource(R.string.search_word),
//            style = MaterialTheme.typography.titleLarge,
//            color = MaterialTheme.colorScheme.primary,
//        )
//        SearchInputField(searchQuery, onQueryChange)
//
//        // for displaying in the future
////        results.forEach { chapter ->
////            Text(
////                text = chapter.title,
////                modifier = Modifier
////                    .clickable {
////                        viewModel.selectChapter(chapter)
////
////                    }
////            )
////        }
//    }
//}
//
//// the bar that change as we type
//@Composable
//fun SearchInputField(value: String, onValueChange: (String) -> Unit) {
//    TextField(
//        value = value,
//        onValueChange = onValueChange,
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(dimensionResource(R.dimen.small))
//            // this is for testing
//            .testTag("searchInputTest")
//    )
//}