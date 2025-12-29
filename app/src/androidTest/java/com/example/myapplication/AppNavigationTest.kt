package com.example.myapplication

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.*
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.data.Book
import com.example.myapplication.data.Chapter
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.ui.screens.Home
import com.example.myapplication.ui.theme.MyApplicationTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.myapplication.ui.screens.Chapters
import dagger.hilt.android.testing.BindValue

@HiltAndroidTest
class AppNavigationTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    // https://developer.android.com/training/dependency-injection/hilt-testing
    @BindValue
    val mockViewModel: BookViewModel = createMockBookViewModel()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    private fun createMockBookViewModel(): BookViewModel {
        val mockViewModel = mockk<BookViewModel>(relaxed = true)
        val testBooks = listOf(
            Book(
                title = "Book 1",
                authorName = "Author 1",
                bookCover = "",
                lastAccessed = LocalDate.now().toString(),
                storageURL = "",
                sourceURL = ""
            ),
            Book(
                title = "Book 2",
                authorName = "Author 2",
                bookCover = "",
                lastAccessed = LocalDate.now().toString(),
                storageURL = "",
                sourceURL = ""
            ),
            Book(
                title = "Book 3",
                authorName = "Author 3",
                bookCover = "",
                lastAccessed = LocalDate.now().toString(),
                storageURL = "",
                sourceURL = ""
            )
        )
        val testChapters = listOf(
            Chapter(
                bookId = 1L,
                chapterName = "Chapter 1: The Beginning",
                chapterContent = "Content of chapter 1",
                lastAccessedLocation = 0,
                lastSentenceRead = 0
            ),
            Chapter(
                bookId = 1L,
                chapterName = "Chapter 2: The Middle",
                chapterContent = "Content of chapter 2",
                lastAccessedLocation = 0,
                lastSentenceRead = 0
            )
        )

        every { mockViewModel.allBooks } returns MutableStateFlow(testBooks)
        every { mockViewModel.allChaptersForBook } returns MutableStateFlow(testChapters)
        every { mockViewModel.selectBook(any()) } answers {
            val book = args[0] as Book
            println("Selected book: ${book.title}")
        }
        every { mockViewModel.selectChapter(any()) } answers {
            val chapter = args[0] as Chapter
            println("Selected Chapter: ${chapter.chapterName}")
        }
        return mockViewModel
    }

    @Test
    fun navigateToDownloadFromHome() {
        composeRule.onNodeWithContentDescription("Home", useUnmergedTree = true)
            .assertExists()
        composeRule.onNodeWithContentDescription("Download", useUnmergedTree = true)
            .performClick()
        composeRule.onAllNodesWithText("Download Book")[0]
            .assertExists()
    }
    @Test
    fun navigateToHomeFromDownLoad() {
        composeRule.onNodeWithContentDescription("Download", useUnmergedTree = true).performClick()
        composeRule.onNodeWithContentDescription("Home", useUnmergedTree = true).performClick()
        composeRule.onNodeWithText("Book 2", useUnmergedTree = true).assertExists()
    }
    @Test
    fun navigateToBookTableOfContentFromHome() {
        composeRule.onNodeWithText("Book 2").performClick()
        composeRule.onNodeWithTag("MainScaffold")
            .performClick() // Exit full screen mode
        composeRule.onNodeWithContentDescription("Search", useUnmergedTree = true)
            .assertExists() // Test search exist on Table of content screen
        composeRule.onNodeWithContentDescription("Download", useUnmergedTree = true)
            .assertExists() // Test download exist on Table of content screen

    }
    @Test
    fun navigateToChapterReadingFromTableOfContent() {
        composeRule.onNodeWithText("Book 1").performClick() // Click on Book 1 from home
        composeRule.onNodeWithText("Chapter 1: The Beginning")
            .performClick() // Click on chapter 1
        composeRule.onNodeWithTag("Scaffold")
            .performClick() // Exit full screen mode (Also test immersive mode)
        composeRule.onNodeWithContentDescription("Search", useUnmergedTree = true)
            .assertExists() // Test Search exists on Reading screen
        composeRule.onNodeWithContentDescription("Download", useUnmergedTree = true)
            .assertExists() // Test Download exists on Reading screen
        composeRule.onNodeWithContentDescription("Table of contents", useUnmergedTree = true)
            .assertExists() // Test Table of contents exists on Reading screen
    }
    @Test
    fun navigateToTableOfContentsFromReading() {
        composeRule.onNodeWithText("Book 1").performClick()
        composeRule.onNodeWithText("Chapter 1: The Beginning")
            .performClick()
        composeRule.onNodeWithTag("Scaffold")
            .performClick()
        composeRule.onNodeWithContentDescription("Table of contents", useUnmergedTree = true)
            .performClick()
        composeRule.onNodeWithText("Chapter 1: The Beginning", useUnmergedTree = true)
            .assertExists()
    }

    @Test
    fun navigateToHomeFromReading() {
        composeRule.onNodeWithText("Book 1").performClick()
        composeRule.onNodeWithText("Chapter 1: The Beginning")
            .performClick()
        composeRule.onNodeWithTag("Scaffold")
            .performClick()
        composeRule.onNodeWithContentDescription("Home", useUnmergedTree = true)
            .performClick()
        composeRule.onNodeWithText("Book 1").assertExists()
    }

    @Test
    fun navigateToHomeFromTableOfContent() {
        composeRule.onNodeWithText("Book 1").performClick()
        composeRule.onNodeWithTag("MainScaffold")
            .performClick()
        composeRule.onNodeWithContentDescription("Home", useUnmergedTree = true)
            .performClick()
        composeRule.onNodeWithText("Book 1").assertExists()
    }

    @Test
    fun navigateToSearchFromTableOfContent() {
        composeRule.onNodeWithText("Book 1").performClick()
        composeRule.onNodeWithTag("MainScaffold")
            .performClick()
        composeRule.onNodeWithContentDescription("Search", useUnmergedTree = true)
            .performClick()
        composeRule.onNodeWithText("Search for word(s) in book")
            .assertExists()
    }

    @Test
    fun testFullNavigationFlow() {
        composeRule.onNodeWithText("Book 2") // The clickable book title Book 2
            .performClick()
        composeRule.onNodeWithTag("MainScaffold")
            .performClick()
        composeRule.onNodeWithText("Chapter 1: The Beginning")
            .performClick()
        composeRule.onNodeWithTag("Scaffold")
            .performClick()
        composeRule.onNodeWithContentDescription("Search", useUnmergedTree = true)
            .performClick()
        composeRule.onNodeWithContentDescription("Download", useUnmergedTree = true) // Testing from Search to download
            .performClick()
        composeRule.onAllNodesWithText("Download Book")[0]
            .assertExists()
        composeRule.onNodeWithContentDescription("Home", useUnmergedTree = true)
            .performClick()
        composeRule.onNodeWithText("Book 2") // Go back to Home
            .assertExists()
    }

}
