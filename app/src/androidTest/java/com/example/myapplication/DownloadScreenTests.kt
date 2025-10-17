package com.example.myapplication
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.screens.DownloadScreen

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import org.junit.Rule

class DownloadScreenTests {
    @get:Rule
    val composeTestRule = createComposeRule()

    //test to see if we have available our textbox and button
    @Test
    fun downloadScreen_hasBoxAndButton() {
        composeTestRule.setContent {
            DownloadScreen(
                bookViewModel = BookViewModel(),
                navController = rememberNavController(),
                navBar = listOf<NavBarButton>()
            )
        }

        // box
        composeTestRule
            .onNodeWithText("Download Book")
            .assertIsDisplayed()

        // button
        composeTestRule
            .onNodeWithText("Download")
            .assertIsDisplayed()
    }

    // test if the textbox is updating correctly when we type
    @Test
    fun downloadScreen_UpdateTyping() {
        composeTestRule.setContent {
            DownloadScreen(
                bookViewModel = BookViewModel(),
                navController = rememberNavController(),
                navBar = listOf<NavBarButton>()
            )
        }

        val input = "ThisIsALink"

        // text field check
        composeTestRule
            .onNode(hasSetTextAction())
            .performTextInput(input)


        // Assert
        composeTestRule
            .onNodeWithText(input)
            .assertIsDisplayed()
    }

}