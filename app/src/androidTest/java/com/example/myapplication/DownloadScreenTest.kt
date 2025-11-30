package com.example.myapplication
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.screens.DownloadScreen
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before

import org.junit.Test

import org.junit.Rule

class DownloadScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()


    //test to see if we have available our textbox and button
    @Test
    fun download_hasButtonText() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            val viewModel: BookViewModel = hiltViewModel()
            val navBar: List<NavBarButton> = emptyList()
            DownloadScreen(
                bookViewModel = viewModel,
                navController = navController,
                navBar = navBar
            )
        }

        composeTestRule.onNodeWithText("Download Book").assertIsDisplayed()
        composeTestRule.onNodeWithTag("downloadButton").assertIsDisplayed()
        composeTestRule.onNodeWithTag("downloadTextField").assertIsDisplayed()
    }

    // test if the textbox is updating correctly when we type
    @Test
    fun download_updateTyping() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            val viewModel: BookViewModel= hiltViewModel()
            val navBar: List<NavBarButton> = emptyList()
            DownloadScreen(
                bookViewModel = viewModel,
                navController = navController,
                navBar = navBar
            )
        }

        val input = "ThisIsALink"

        // text field check
        composeTestRule
            .onNodeWithTag("downloadTextField")
            .performTextInput(input)

        // text change
        composeTestRule
            .onNodeWithTag("downloadTextField")
            .assertIsDisplayed()
    }

}