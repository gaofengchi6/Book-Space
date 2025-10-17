package com.example.myapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.models.Book
import com.example.myapplication.models.Chapter
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.screens.TableOfContentsScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TableOfContentTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun columnAndLazyColumnIsDisplayed() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel: BookViewModel = viewModel()
                val chapter : List<Chapter> = listOf(
                    Chapter("1", "Chapter 1: The Beginning", "This is the first sample chapter.", 1),
                    Chapter("2", "Chapter 2: The Journey", "This is the second sample chapter.", 2),
                    Chapter("3", "Chapter 3: The End", "This is the last sample chapter.", 3)
                )
                bookViewModel.currentBook = Book(
                    id = "1",
                    title = "Book 1",
                    author = "Author 1",
                    coverImageUrl = "url",
                    lastAccessed = "lastAccessed",
                    chapters = chapter,
                    totalPages = 120,
                    currentPage = 1
                )
                val navBar: List<NavBarButton> = emptyList()
                TableOfContentsScreen(navController, bookViewModel, navBar)
            }
        }

        composeTestRule.onNodeWithTag("Column", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("LazyColumn", useUnmergedTree = true).assertExists().assertIsDisplayed()
    }



}
