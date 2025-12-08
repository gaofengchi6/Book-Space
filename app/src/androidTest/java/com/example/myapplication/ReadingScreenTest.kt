package com.example.myapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.tts.TtsViewModel
import com.example.myapplication.ui.screens.ReadingScreen
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

class ReadingScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()
    @Test
    fun readingScreen_hasScaffold() {
        val mockBookViewModel = mockk<BookViewModel>(relaxed = true)
        val mockTtsViewModel = mockk<TtsViewModel>(relaxed = true)

        every { mockBookViewModel.allChaptersForBook } returns MutableStateFlow(emptyList())
        every { mockTtsViewModel.isPlaying } returns MutableStateFlow(false)

        composeTestRule.setContent {
            val navController = rememberNavController()
            val bookViewModel = mockBookViewModel
            val navBar: List<NavBarButton> = emptyList()
            val ttsViewModel = mockTtsViewModel
            ReadingScreen(navController, bookViewModel, ttsViewModel, navBar)
        }
        composeTestRule.onNodeWithTag("Scaffold").assertIsDisplayed()
    }

}