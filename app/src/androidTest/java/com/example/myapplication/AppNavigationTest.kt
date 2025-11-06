package com.example.myapplication

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.*
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class AppNavigationTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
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
        composeRule.onNodeWithText("Book 2").assertExists()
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
