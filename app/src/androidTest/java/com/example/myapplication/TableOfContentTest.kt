package com.example.myapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.screens.TableOfContentsScreen
import com.example.myapplication.data.Book
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.ui.theme.MyApplicationTheme
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class TableOfContentScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun tableOfContentsScreen_hasScaffold() {
        val mockBookViewModel = mockk<BookViewModel>(relaxed = true)
        val testBook = Book(
            title = "Test Book",
            authorName = "Test Author",
            bookCover = "",
            lastAccessed = LocalDate.now().toString(),
            storageURL = "",
            sourceURL = ""
        )
        every { mockBookViewModel.currentBook } returns testBook
        every { mockBookViewModel.allChaptersForBook } returns MutableStateFlow(emptyList())
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val navBar: List<NavBarButton> = emptyList()
                TableOfContentsScreen(navController, mockBookViewModel, navBar)
            }
        }
        composeTestRule.onNodeWithTag("MainScaffold").assertIsDisplayed()
    }
}