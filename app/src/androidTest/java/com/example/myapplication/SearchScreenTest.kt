//package com.example.myapplication
//import androidx.compose.ui.test.assertIsDisplayed
//import androidx.compose.ui.test.hasSetTextAction
//import androidx.compose.ui.test.junit4.createComposeRule
//import androidx.compose.ui.test.onNodeWithText
//import androidx.compose.ui.test.performTextInput
//import androidx.navigation.NavController
//import androidx.navigation.compose.rememberNavController
//import androidx.test.core.app.ApplicationProvider
//import com.example.myapplication.models.NavBarButton
//import com.example.myapplication.screens.DownloadScreen
//import com.example.myapplication.screens.SearchInputField
//import androidx.compose.ui.test.junit4.createComposeRule
//import androidx.compose.ui.test.onNodeWithTag
//import androidx.compose.ui.test.assertIsDisplayed
//import androidx.compose.ui.test.performTextInput
//import com.example.myapplication.screens.SearchScreen
//
//
//import org.junit.Before
//
//import org.junit.Test
//
//import org.junit.Rule
//
//class SearchScreenTest {
//    @get:Rule
//    val composeTestRule = createComposeRule()
//
//    // test to see if the field for input exist
//    @Test
//    fun searchScreen_hasInputField() {
//        composeTestRule.setContent {
//            val navController = rememberNavController()
//            val viewModel = BookViewModel()
//            val navBar: List<NavBarButton> = emptyList()
//            SearchScreen(navController, viewModel, navBar)
//        }
//        // check for message
//        composeTestRule.onNodeWithText("Search for word(s) in book").assertIsDisplayed()
//
//        // check input
//        composeTestRule.onNodeWithTag("searchInputTest").assertIsDisplayed()
//    }
//
//    // test to see if input gets updated as we type
//    @Test
//    fun searchScreen_inputUpdate() {
//        composeTestRule.setContent {
//            val navController = rememberNavController()
//            val viewModel = BookViewModel()
//            val navBar: List<NavBarButton> = emptyList()
//            SearchScreen(navController, viewModel, navBar)
//        }
//
//        val input = "Chapter 1"
//
//        composeTestRule
//            .onNodeWithTag("searchInputTest")
//            .performTextInput(input)
//
//        // Confirm change
//        composeTestRule
//            .onNodeWithTag("searchInputTest")
//            .assertIsDisplayed()
//    }
//
//    // confirm the existence of the search content
//    @Test
//    fun searchScreen_contentExist() {
//        composeTestRule.setContent {
//            val navController = rememberNavController()
//            val viewModel = BookViewModel()
//            val navBar: List<NavBarButton> = emptyList()
//            SearchScreen(navController, viewModel, navBar)
//        }
//
//        //  content
//        composeTestRule.onNodeWithTag("searchContentTest").assertIsDisplayed()
//    }
//
//
//}