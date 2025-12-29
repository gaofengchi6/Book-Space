package com.example.myapplication
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.ui.theme.MyApplicationTheme
import io.mockk.every
import io.mockk.mockk
import org.junit.Rule
import org.junit.Test
import com.example.myapplication.ui.screens.DownloadScreen
class DownloadScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun createMockBookViewModel(): BookViewModel {
        val mockViewModel = mockk<BookViewModel>(relaxed = true)
        every { mockViewModel.statusForDownload } returns ""
        every { mockViewModel.parsingProgress } returns ""
        every { mockViewModel.parsingPercentage } returns 0
        every { mockViewModel.isParsing } returns false

        every { mockViewModel.initBookRepository() } returns Unit
        every { mockViewModel.clearStatus() } returns Unit
        every { mockViewModel.updateParsingProgress(any(), any()) } returns Unit
        every { mockViewModel.downloadBook(any(), any()) } returns Unit
        return mockViewModel
    }

    @Test
    fun downloadScreen_displayTitle() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = createMockBookViewModel()
                val navBar: List<NavBarButton> = emptyList()
                DownloadScreen(bookViewModel, navController, navBar)
            }
        }
        composeTestRule.onNodeWithText("Download Book", substring = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun downloadScreen_hasInputField() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = createMockBookViewModel()
                val navBar: List<NavBarButton> = emptyList()
                DownloadScreen(bookViewModel, navController, navBar)
            }
        }
        composeTestRule.onNodeWithTag("downloadTextField")
            .assertExists()
            .assertIsDisplayed()
            .assertIsEnabled()
    }

    @Test
    fun downloadScreen_hasDownloadButton() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = createMockBookViewModel()
                val navBar: List<NavBarButton> = emptyList()
                DownloadScreen(bookViewModel, navController, navBar)
            }
        }
        composeTestRule.onNodeWithTag("downloadButton")
            .assertExists()
            .assertIsDisplayed()
            .assertIsNotEnabled()
    }
    @Test
    fun downloadScreen_inputFieldAcceptsText() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = createMockBookViewModel()
                val navBar: List<NavBarButton> = emptyList()
                DownloadScreen(bookViewModel, navController, navBar)
            }
        }
        val testUrl = "https://example.com/book.zip"
        composeTestRule.onNodeWithTag("downloadTextField")
            .performTextInput(testUrl)
        composeTestRule.onNodeWithTag("downloadButton")
            .assertIsEnabled()
    }

    @Test
    fun downloadScreen_buttonEnabledWithInput() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = createMockBookViewModel()
                val navBar: List<NavBarButton> = emptyList()
                DownloadScreen(bookViewModel, navController, navBar)
            }
        }
        composeTestRule.onNodeWithTag("downloadButton")
            .assertIsNotEnabled()
        composeTestRule.onNodeWithTag("downloadTextField")
            .performTextInput("test")
        composeTestRule.onNodeWithTag("downloadButton")
            .assertIsEnabled()
    }

    @Test
    fun downloadScreen_doesNotShowProgressWhenNotParsing() {
        val mockViewModel = createMockBookViewModel()
        every { mockViewModel.isParsing } returns false
        every { mockViewModel.parsingProgress } returns "Test Progress"
        every { mockViewModel.parsingPercentage } returns 50

        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = mockViewModel
                val navBar: List<NavBarButton> = emptyList()
                DownloadScreen(bookViewModel, navController, navBar)
            }
        }
        composeTestRule.onNodeWithText("Test Progress")
            .assertDoesNotExist()
    }

    @Test
    fun downloadScreen_showsProgressWhenParsing() {
        val mockViewModel = createMockBookViewModel()
        every { mockViewModel.isParsing } returns true
        every { mockViewModel.parsingProgress } returns "Parsing book content..."
        every { mockViewModel.parsingPercentage } returns 75

        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = mockViewModel
                val navBar: List<NavBarButton> = emptyList()
                DownloadScreen(bookViewModel, navController, navBar)
            }
        }
        composeTestRule.onNodeWithText("Parsing book content...", substring = true)
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("75%")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun downloadScreen_showsSuccessMessage() {
        val mockViewModel = createMockBookViewModel()
        every { mockViewModel.statusForDownload } returns "Book downloaded successfully!"

        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = mockViewModel
                val navBar: List<NavBarButton> = emptyList()
                DownloadScreen(bookViewModel, navController, navBar)
            }
        }
        composeTestRule.onNodeWithText("Book downloaded successfully!", substring = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun downloadScreen_showsErrorMessage() {
        val mockViewModel = createMockBookViewModel()
        every { mockViewModel.statusForDownload } returns "Error: Failed to download book"

        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = mockViewModel
                val navBar: List<NavBarButton> = emptyList()
                DownloadScreen(bookViewModel, navController, navBar)
            }
        }
        composeTestRule.onNodeWithText("Error: Failed to download book", substring = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun downloadScreen_disablesInputDuringParsing() {
        val mockViewModel = createMockBookViewModel()
        every { mockViewModel.isParsing } returns true
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = mockViewModel
                val navBar: List<NavBarButton> = emptyList()
                DownloadScreen(bookViewModel, navController, navBar)
            }
        }
        composeTestRule.onNodeWithTag("downloadTextField")
            .assertIsNotEnabled()
        composeTestRule.onNodeWithTag("downloadButton")
            .assertIsNotEnabled()
    }

    @Test
    fun downloadScreen_enablesInputAfterParsing() {
        val mockViewModel = createMockBookViewModel()
        every { mockViewModel.isParsing } returns false

        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = mockViewModel
                val navBar: List<NavBarButton> = emptyList()
                DownloadScreen(bookViewModel, navController, navBar)
            }
        }
        composeTestRule.onNodeWithTag("downloadTextField")
            .assertIsEnabled()
        composeTestRule.onNodeWithTag("downloadTextField")
            .performTextInput("test")
        composeTestRule.onNodeWithTag("downloadButton")
            .assertIsEnabled()
    }

    @Test
    fun downloadScreen_handlesButtonClick() {
        var downloadCalled = false
        val mockViewModel = createMockBookViewModel()
        every { mockViewModel.downloadBook(any(), any()) } answers {
            downloadCalled = true
        }
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = mockViewModel
                val navBar: List<NavBarButton> = emptyList()
                DownloadScreen(bookViewModel, navController, navBar)
            }
        }
        val testUrl = "https://example.com/test-book.zip"
        composeTestRule.onNodeWithTag("downloadTextField")
            .performTextInput(testUrl)
        composeTestRule.onNodeWithTag("downloadButton")
            .performClick()
    }

    @Test
    fun downloadScreen_showsProgressIndicator() {
        val mockViewModel = createMockBookViewModel()
        every { mockViewModel.isParsing } returns true
        every { mockViewModel.parsingProgress } returns "Processing..."
        every { mockViewModel.parsingPercentage } returns 50

        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = mockViewModel
                val navBar: List<NavBarButton> = emptyList()
                DownloadScreen(bookViewModel, navController, navBar)
            }
        }
        composeTestRule.onNodeWithText("50%")
            .assertExists()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Processing...")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun downloadScreen_emptyState() {
        val mockViewModel = createMockBookViewModel()
        every { mockViewModel.statusForDownload } returns ""
        every { mockViewModel.isParsing } returns false

        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel = mockViewModel
                val navBar: List<NavBarButton> = emptyList()
                DownloadScreen(bookViewModel, navController, navBar)
            }
        }
        composeTestRule.onNodeWithText("Download Book", substring = true)
            .assertExists()

        composeTestRule.onNodeWithTag("downloadTextField")
            .assertExists()
        composeTestRule.onNodeWithTag("downloadButton")
            .assertExists()
            .assertIsNotEnabled()
        composeTestRule.onNodeWithText("success", substring = true, ignoreCase = true)
            .assertDoesNotExist()
        composeTestRule.onNodeWithText("error", substring = true, ignoreCase = true)
            .assertDoesNotExist()
        composeTestRule.onNodeWithText("%")
            .assertDoesNotExist()
    }
}