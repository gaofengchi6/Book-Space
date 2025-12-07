package com.example.myapplication.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.navigation.NavController
import com.example.myapplication.BookViewModel
import com.example.myapplication.R
//import com.example.myapplication.models.Chapter
import com.example.myapplication.data.Chapter
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.navigation.AdaptNavigationBar
import com.example.myapplication.navigation.NavRoutes
import com.example.myapplication.utility.rememberImmersiveController
import org.jsoup.Jsoup
import java.io.File

/***
 * @param navController
 * @param viewModel
 * @param navBar
 * Displays a the chapter titles on an immersive screen
 */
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
                    .padding(innerPadding)
                    .fillMaxWidth()
                    .testTag("Column"),
                horizontalAlignment  = Alignment.CenterHorizontally
            ){
                Spacer(modifier = Modifier.padding(top = dimensionResource(R.dimen.small)))
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("TextBox1")
                )
                val chapters = viewModel.allChaptersForBook.collectAsState()
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.small))
                            .border(
                                dimensionResource(R.dimen.micro),
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(dimensionResource(R.dimen.small))
                            )
                            .testTag("LazyColumn")
                    ) {
                        items(chapters.value.size) { index ->
                            val chapter = chapters.value[index]
                            Chapters(chapter, viewModel, navController)
                        }
                    }
            }
    }?: Text(text = "No book selected", modifier = Modifier.testTag("TextBox3"))
    }
}

/***
 * @param chapter
 * @param viewModel
 * @param navController
 * Displays the chapters in the currently selected book
 */
@Composable
fun Chapters(chapter: Chapter, viewModel: BookViewModel, navController: NavController){
    Text(
        text = formatChapterName(chapter.chapterName),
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
            .border(
                dimensionResource(R.dimen.micro),
                MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.shapes.small
            )
            .padding(dimensionResource(R.dimen.medium))
            .testTag("TextBox2"),
    )
}

@Composable
fun formatChapterName(fileName: String): String {
    return fileName
            .replace('_', ' ')
            .split(' ')
            .joinToString(" ") {
                word -> word.replaceFirstChar { it.uppercaseChar() }
            }
}