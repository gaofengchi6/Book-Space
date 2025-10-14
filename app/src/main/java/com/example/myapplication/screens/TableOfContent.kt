package com.example.myapplication.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication.BookViewModel
import com.example.myapplication.navigation.NavRoutes

@Composable
fun TableOfContentsScreen(navController: NavController, viewModel: BookViewModel) {
    var currentBook = viewModel.currentBook
    currentBook?.let { book ->
        Column (modifier = Modifier.padding(15.dp)){
            Text(book.title)
            LazyColumn {
                items(book.chapters.size) { index ->
                    val chapter  =book.chapters[index]
                    Text(
                        text = chapter.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable{
                                viewModel.selectChapter(chapter)
                                navController.navigate(NavRoutes.Reading.route) // to reading
                            }.padding(10.dp)
                    )
                }
            }
        }
    }?: Text("No book selected")
}