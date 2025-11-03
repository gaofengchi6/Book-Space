//package com.example.myapplication
//
//import androidx.compose.ui.test.assert
//import androidx.compose.ui.test.assertCountEquals
//import androidx.compose.ui.test.assertIsDisplayed
//import androidx.compose.ui.test.assertTextEquals
//import androidx.compose.ui.test.hasParent
//import androidx.compose.ui.test.hasTestTag
//import androidx.compose.ui.test.junit4.createComposeRule
//import androidx.compose.ui.test.onAllNodesWithTag
//import androidx.compose.ui.test.onNodeWithTag
//import androidx.lifecycle.viewmodel.compose.viewModel
//import androidx.navigation.compose.rememberNavController
//import androidx.test.ext.junit.runners.AndroidJUnit4
//import com.example.myapplication.models.Book
//import com.example.myapplication.models.Chapter
//import com.example.myapplication.models.NavBarButton
//import com.example.myapplication.screens.TableOfContentsScreen
//import com.example.myapplication.ui.theme.MyApplicationTheme
//import org.junit.Rule
//import org.junit.Test
//import org.junit.runner.RunWith
//
//@RunWith(AndroidJUnit4::class)
//class TableOfContentTest {
//
//    @get:Rule
//    val composeTestRule = createComposeRule()
//
//    @Test
//    fun tableOfContentsScreenTest() {
//        composeTestRule.setContent {
//            MyApplicationTheme {
//                val navController = rememberNavController()
//                val bookViewModel: BookViewModel = viewModel()
//                val navBar: List<NavBarButton> = emptyList()
//                TableOfContentsScreen(navController, bookViewModel, navBar)
//            }
//        }
//        composeTestRule.onNodeWithTag("MainScaffold").assertExists().assertIsDisplayed()
//        composeTestRule.onNodeWithTag("Column", useUnmergedTree = true).assertExists().assert(hasParent(hasTestTag("MainScaffold"))).assertIsDisplayed()
//        composeTestRule.onNodeWithTag("TextBox1", useUnmergedTree = true).assertExists().assert(hasParent(hasTestTag("Column"))).assertIsDisplayed()
//        composeTestRule.onNodeWithTag("LazyColumn", useUnmergedTree = true).assertExists().assert(hasParent(hasTestTag("Column"))).assertIsDisplayed()
//
//
//        val chapters = composeTestRule.onAllNodesWithTag("TextBox2", useUnmergedTree = true)
//        chapters.assertCountEquals(3)
//
//        for (i in 0..2) {
//            chapters[i].assertExists().assertIsDisplayed()
//        }
//    }
//}
