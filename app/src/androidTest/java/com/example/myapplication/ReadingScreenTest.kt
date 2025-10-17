package com.example.myapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.screens.*
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReadingScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // WORKS
    @Test
    fun scaffoldIsDisplayed() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel: BookViewModel = viewModel()
                val navBar: List<NavBarButton> = emptyList()
                ReadingScreen(navController, bookViewModel, navBar)
            }
        }
        composeTestRule.onNodeWithTag("Scaffold").assertExists().assertIsDisplayed()
    }

    //WORKS
    @Test
    fun boxIsDisplayed() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel: BookViewModel = viewModel()
                val navBar: List<NavBarButton> = emptyList()
                ReadingScreen(navController, bookViewModel, navBar)
            }
        }
        composeTestRule.onNodeWithTag("Column").assertExists().assertIsDisplayed()
    }

    // WORKS
    @Test
    fun horizontalPagerIsDisplayed() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel: BookViewModel = viewModel()
                val navBar: List<NavBarButton> = emptyList()
                ReadingScreen(navController, bookViewModel, navBar)
            }
        }
        composeTestRule.onNodeWithTag("HorizontalPager").assertExists().assertIsDisplayed()
    }
}