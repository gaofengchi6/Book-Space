package com.example.myapplication.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import android.app.Activity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.navigation.NavController
import com.example.myapplication.BookViewModel
import com.example.myapplication.R
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.navigation.AdaptNavigationBar
import com.example.myapplication.navigation.NavRoutes
import com.example.myapplication.utility.rememberImmersiveController

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun TableOfContentsScreen(navController: NavController, viewModel: BookViewModel, navBar: List<NavBarButton>) {
    val immersiveController = rememberImmersiveController()
    LaunchedEffect(Unit) {
        immersiveController.enterImmersive()
    }
    DisposableEffect(Unit) {
        onDispose {
            immersiveController.exitImmersive()
        }
    }
    val context = LocalContext.current
    val windowSize = calculateWindowSizeClass(context as Activity)
    var currentBook = viewModel.currentBook
    Scaffold(
        modifier = Modifier.clickable { immersiveController.toggleImmersive() }
            .testTag("MainScaffold"),
        bottomBar = {
            if (!immersiveController.isImmersiveState) {
                AdaptNavigationBar(navController, navBar, windowSize.widthSizeClass)
            }
        }
    ) { innerPadding ->
    currentBook?.let { book ->
            Column (
                modifier = Modifier
//                    .padding(dimensionResource(R.dimen.large))
                    .padding(innerPadding)
                    .fillMaxWidth()
                    .testTag("Column"),
                horizontalAlignment  = Alignment.CenterHorizontally
            ){
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("TextBox1")
                )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
//                            .fillMaxHeight()
                            .padding(dimensionResource(R.dimen.small))
                            .border(
                                dimensionResource(R.dimen.micro),
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(dimensionResource(R.dimen.small))
                            )
                            .testTag("LazyColumn")
                    ) {
                        items(book.chapters.size) { index ->
                            val chapter  =book.chapters[index]
                            Text(
                                text = chapter.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable{
                                        viewModel.selectChapter(chapter)
                                        navController.navigate(NavRoutes.Reading.route) // to reading
                                    }
                                    .padding(dimensionResource(R.dimen.small))
                                    .background(
                                        MaterialTheme.colorScheme.surfaceContainer,
                                        MaterialTheme.shapes.medium)
                                    // https://developer.android.com/reference/kotlin/androidx/tv/material3/Border
                                    .border(
                                        dimensionResource(R.dimen.micro),
                                        MaterialTheme.colorScheme.primary,
                                        shape = MaterialTheme.shapes.small
                                    )
                                    .padding(dimensionResource(R.dimen.medium))
                                    .testTag("TextBox2"),
                            )
                        }
                    }
        }
    }?: Text(text = "No book selected", modifier = Modifier.testTag("TextBox3"))
    }
}