package com.example.myapplication.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.myapplication.R
import androidx.navigation.NavController
import com.example.myapplication.BookViewModel
import com.example.myapplication.utility.rememberImmersiveController
import com.example.myapplication.navigation.NavRoutes
@Composable
fun ReadingScreen(navController: NavController, viewModel: BookViewModel) {
    val immersiveController = rememberImmersiveController()
    LaunchedEffect(Unit) {
        immersiveController.enterImmersive()
    }
    DisposableEffect(Unit) {
        onDispose {
            immersiveController.exitImmersive()
        }
    }
    val chapter = viewModel.currentChapter

    Scaffold(
        bottomBar = {
            if (!immersiveController.isImmersiveState) {
                BottomNavBar(navController)
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .clickable { immersiveController.toggleImmersive() },
            contentAlignment = Alignment.Center
        ) {
            Text(text = chapter?.content ?: stringResource(R.string.no_chapter_selected))
        }
    }

}

@Composable
fun BottomNavBar(navController: NavController) {
    Row(

    ) {
        NavButton(stringResource(R.string.table_of_content_navigation)) {
            navController.navigate(NavRoutes.TableOfContents.route) {
                popUpTo(NavRoutes.Reading.route)
            }
        }

        NavButton(stringResource(R.string.home_navigation)) {
            navController.navigate(NavRoutes.Home.route) {
                popUpTo(NavRoutes.Reading.route)
            }
        }
    }
}

@Composable
private fun NavButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick
    ) {
        Text(label)
    }
}

