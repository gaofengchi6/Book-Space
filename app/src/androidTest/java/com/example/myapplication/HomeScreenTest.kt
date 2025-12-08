package com.example.myapplication

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasParent
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.data.Book
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.ui.screens.Home
import com.example.myapplication.ui.theme.MyApplicationTheme
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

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

        every { mockViewModel.allBooks } returns MutableStateFlow(testBooks)
        every { mockViewModel.selectBook(any()) } answers {
            val book = args[0] as Book
            println("Selected book: ${book.title}")
        }

        return mockViewModel
    }

    @Test
    fun homeScreen_hasNavigationButton() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = createMockBookViewModel()
                val navBar: List<NavBarButton> = emptyList()
                Home(navController, bookViewModel, navBar)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("Button").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("ButtonText", useUnmergedTree = true).assertExists()
            .assert(hasParent(hasTestTag("Button"))).assertTextEquals("Download Book")
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_hasLogo() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = createMockBookViewModel()
                val navBar: List<NavBarButton> = emptyList()
                Home(navController, bookViewModel, navBar)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("LogoImage").assertExists().assertIsDisplayed()
            .assert(hasContentDescription("Book Store Logo"))
    }

    @Test
    fun homeTest() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = createMockBookViewModel()
                val navBar: List<NavBarButton> = emptyList()
                Home(navController, bookViewModel, navBar)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("Scaffold").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("HomeColumn", useUnmergedTree = true).assertExists()
            .assert(hasParent(hasTestTag("Scaffold"))).assertIsDisplayed()
    }

    @Test
    fun displayBookshelfTest() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = createMockBookViewModel()
                val navBar: List<NavBarButton> = emptyList()
                Home(navController, bookViewModel, navBar)
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("BookshelfColumn").assertExists().assertIsDisplayed()

        val surfaces = composeTestRule.onAllNodesWithTag("Surface", useUnmergedTree = true)
        surfaces.assertCountEquals(3)

        val rows = composeTestRule.onAllNodesWithTag("BookshelfRow", useUnmergedTree = true)
        rows.assertCountEquals(3)

        for (i in 0..2) {
            surfaces[i].assertExists().assert(hasParent(hasTestTag("BookshelfColumn")))
                .assertIsDisplayed()
            rows[i].assertExists().assert(hasParent(hasTestTag("Surface"))).assertIsDisplayed()
        }
    }

    @Test
    fun bookCover_shouldBeDisplayed() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = createMockBookViewModel()
                val navBar: List<NavBarButton> = emptyList()
                Home(navController, bookViewModel, navBar)
            }
        }

        composeTestRule.waitForIdle()
        val images = composeTestRule.onAllNodesWithTag("BookCoverImage")
        images.assertCountEquals(3)

        for (i in 0..2) {
            images[i].assertExists().assertIsDisplayed()
        }
    }

    @Test
    fun bookInformation_shouldDisplayCorrectly(){
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = createMockBookViewModel()
                val navBar: List<NavBarButton> = emptyList()
                Home(navController, bookViewModel, navBar)
            }
        }
        composeTestRule.waitForIdle()
        val columns = composeTestRule.onAllNodesWithTag("BookColumn", useUnmergedTree = true)
        columns.assertCountEquals(3)

        val titles = composeTestRule.onAllNodesWithTag("BookText", useUnmergedTree = true)
        titles.assertCountEquals(3)

        val dates = composeTestRule.onAllNodesWithTag("DateText", useUnmergedTree = true)
        titles.assertCountEquals(3)

        for (i in 0..2) {
            columns[i].assertExists().assertIsDisplayed()
            titles[i].assertExists().assert(hasParent(hasTestTag("BookColumn"))).assertIsDisplayed()
            dates[i].assertExists().assert(hasParent(hasTestTag("BookColumn"))).assertIsDisplayed()
        }
    }

    @Test
    fun bookTitles_shouldBeDisplayed() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = createMockBookViewModel()
                val navBar: List<NavBarButton> = emptyList()
                Home(navController, bookViewModel, navBar)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Book 1").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithText("Book 2").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithText("Book 3").assertExists().assertIsDisplayed()
    }

}