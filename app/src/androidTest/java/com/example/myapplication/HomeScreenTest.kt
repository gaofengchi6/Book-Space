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
import androidx.compose.ui.test.performClick
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.screens.Home
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Loop: https://www.programiz.com/kotlin-programming/for-loop
// Test Syntax: https://developer.android.com/develop/ui/compose/testing/apis
@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // WORKS
    @Test
    fun navigationButtonTest() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel: BookViewModel = viewModel()
                val navBar: List<NavBarButton> = emptyList()
                Home(navController, bookViewModel, navBar)
            }
        }
        composeTestRule.onNodeWithTag("Button").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("ButtonText", useUnmergedTree = true).assertExists()
            .assert(hasParent(hasTestTag("Button"))).assertTextEquals("Download Book")
            .assertIsDisplayed()
    }

    // WORKS
    @Test
    fun bookReadingAppLogoTest() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel: BookViewModel = viewModel()
                val navBar: List<NavBarButton> = emptyList()
                Home(navController, bookViewModel, navBar)
            }
        }
        composeTestRule.onNodeWithTag("LogoImage").assertExists().assertIsDisplayed()
            .assert(hasContentDescription("Book Store Logo"))
    }

    @Test
    fun homeTest() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel: BookViewModel = viewModel()
                val navBar: List<NavBarButton> = emptyList()
                Home(navController, bookViewModel, navBar)
            }
        }
        composeTestRule.onNodeWithTag("Scaffold").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("HomeColumn", useUnmergedTree = true).assertExists()
            .assert(hasParent(hasTestTag("Scaffold"))).assertIsDisplayed()
    }

    @Test
    fun displayBookshelfTest() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel: BookViewModel = viewModel()
                val navBar: List<NavBarButton> = emptyList()
                Home(navController, bookViewModel, navBar)
            }
        }

        composeTestRule.onNodeWithTag("BookshelfColumn").assertExists().assertIsDisplayed()

        val surfaces = composeTestRule.onAllNodesWithTag("Surface", useUnmergedTree = true)
        surfaces.assertCountEquals(3)

        val rows = composeTestRule.onAllNodesWithTag("BookshelfRow", useUnmergedTree = true)
        rows.assertCountEquals(3)

//        val columns = composeTestRule.onAllNodesWithTag("BookColumn", useUnmergedTree = true)
//        columns.assertCountEquals(3)

//        val titles = composeTestRule.onAllNodesWithTag("BookText", useUnmergedTree = true)
//        titles.assertCountEquals(3)
//
//        val dates = composeTestRule.onAllNodesWithTag("DateText", useUnmergedTree = true)
//        titles.assertCountEquals(3)

        for (i in 0..2) {
            surfaces[i].assertExists().assert(hasParent(hasTestTag("BookshelfColumn")))
                .assertIsDisplayed()
            rows[i].assertExists().assert(hasParent(hasTestTag("Surface"))).assertIsDisplayed()
//            columns[i].assertExists().assert(hasParent(hasTestTag("BookshelfRow")))
//                .assertIsDisplayed()
//            titles[i].assertExists().assert(hasParent(hasTestTag("BookColumn"))).assertIsDisplayed()
//            dates[i].assertExists().assert(hasParent(hasTestTag("BookColumn"))).assertIsDisplayed()
        }
    }

    @Test
    fun BookCoverTest() {
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel: BookViewModel = viewModel()
                val navBar: List<NavBarButton> = emptyList()
                Home(navController, bookViewModel, navBar)
            }
        }

        val images = composeTestRule.onAllNodesWithTag("BookCoverImage")
        images.assertCountEquals(3)

        for (i in 0..2) {
            images[i].assertExists().assertIsDisplayed()
        }
    }

    @Test
    fun BookInformationTest(){
        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val bookViewModel: BookViewModel = viewModel()
                val navBar: List<NavBarButton> = emptyList()
                Home(navController, bookViewModel, navBar)
            }
        }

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
}