package com.example.myapplication.screens

import android.app.Activity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication.BookViewModel
import com.example.myapplication.R
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.navigation.AdaptNavigationBar
import com.example.myapplication.navigation.NavRoutes

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun TableOfContentsScreen(navController: NavController, viewModel: BookViewModel, navBar: List<NavBarButton>) {
    val context = LocalContext.current
    val windowSize = calculateWindowSizeClass(context as Activity)
    var currentBook = viewModel.currentBook

    Scaffold(
        bottomBar = {
            AdaptNavigationBar(navController, navBar, windowSize.widthSizeClass)
        }
    ) { innerPadding ->
        currentBook?.let { book ->
//        Card(modifier = Modifier){
            Column(
                modifier = Modifier
                    .padding(dimensionResource(R.dimen.padding_medium))
                    .padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
                Text(book.title)
//                Card(modifier = Modifier){
                LazyColumn {
                    items(book.chapters.size) { index ->
                        val chapter = book.chapters[index]
                        Text(
                            text = chapter.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectChapter(chapter)
                                    navController.navigate(NavRoutes.Reading.route) // to reading
                                }.padding(dimensionResource(R.dimen.padding_medium))
                        )
                    }
                }
//                }

//            }
            }
        } ?: Text("No book selected")
    }

}