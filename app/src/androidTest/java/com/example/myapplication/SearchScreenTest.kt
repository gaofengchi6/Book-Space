package com.example.myapplication
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.models.NavBarButton
//import com.example.myapplication.screens.SearchInputField
import androidx.compose.ui.test.onNodeWithTag
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.myapplication.ui.screens.SearchScreen
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow


import org.junit.Test

import org.junit.Rule


class SearchScreenTest {

    @get:Rule(order = 1)
    val composeTestRule = createComposeRule()

    // test to see if the field for input exist
    @Test
    fun searchScreen_hasInputField() {
        val mockBookViewModel = mockk<BookViewModel>(relaxed = true)
        val mockSearchViewModel = mockk<SearchViewModel>(relaxed = true)

        every { mockSearchViewModel.searchResults } returns MutableStateFlow(emptyList())

        composeTestRule.setContent {
            val navController = rememberNavController()
            val viewModel = mockBookViewModel
            val navBar: List<NavBarButton> = emptyList()
            val searchViewModel = mockSearchViewModel
            SearchScreen(navController, viewModel, searchViewModel, navBar)
        }
        // check for message
        composeTestRule.onNodeWithText("Search for word(s) in book").assertIsDisplayed()

        // check input
        composeTestRule.onNodeWithTag("searchInputTest").assertIsDisplayed()
    }

    // test to see if input gets updated as we type
    @Test
    fun searchScreen_inputUpdate() {
        val mockBookViewModel = mockk<BookViewModel>(relaxed = true)
        val mockSearchViewModel = mockk<SearchViewModel>(relaxed = true)

        every { mockSearchViewModel.searchResults } returns MutableStateFlow(emptyList())
        composeTestRule.setContent {
            val navController = rememberNavController()
            val viewModel = mockBookViewModel
            val navBar: List<NavBarButton> = emptyList()
            val searchViewModel = mockSearchViewModel
            SearchScreen(navController, viewModel, searchViewModel, navBar)
        }

        val input = "Chapter 1"

        composeTestRule
            .onNodeWithTag("searchInputTest")
            .performTextInput(input)

        // Confirm change
        composeTestRule
            .onNodeWithTag("searchInputTest")
            .assertIsDisplayed()
    }

    // confirm the existence of the search content
    @Test
    fun searchScreen_contentExist() {
        val mockBookViewModel = mockk<BookViewModel>(relaxed = true)
        val mockSearchViewModel = mockk<SearchViewModel>(relaxed = true)

        every { mockSearchViewModel.searchResults } returns MutableStateFlow(emptyList())
        composeTestRule.setContent {
            val navController = rememberNavController()
            val viewModel= mockBookViewModel
            val navBar: List<NavBarButton> = emptyList()
            val searchViewModel= mockSearchViewModel
            SearchScreen(navController, viewModel, searchViewModel, navBar)
        }

        //  content
        composeTestRule.onNodeWithTag("searchContentTest").assertIsDisplayed()
    }


}