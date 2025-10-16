package com.example.myapplication.screens

import android.app.Activity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.navigation.NavController
import com.example.myapplication.BookViewModel
import com.example.myapplication.R
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.navigation.AdaptNavigationBar
import com.example.myapplication.utility.ImmersiveController
import com.example.myapplication.utility.rememberImmersiveController

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun ReadingScreen(
    navController: NavController, viewModel: BookViewModel, navBar: List<NavBarButton>
) {
//    val verticalScrollState = rememberScrollState()
    val immersiveController = rememberImmersiveController()
    LaunchedEffect(Unit) {
        immersiveController.enterImmersive()
    }
    DisposableEffect(Unit) {
        onDispose {
            immersiveController.exitImmersive()
        }
    }

    val context = LocalContext.current
    val windowSize = calculateWindowSizeClass(context as Activity)

    Scaffold(
        modifier = Modifier.testTag("Scaffold"), bottomBar = {
            if (!immersiveController.isImmersiveState) {
                AdaptNavigationBar(navController, navBar, windowSize.widthSizeClass)
            }
        }) { padding ->
        HorizontalScroll(viewModel, immersiveController, padding)
//        Box(
//            modifier = Modifier
//                .padding(padding)
//                .verticalScroll(verticalScrollState)
//                .clickable { immersiveController.toggleImmersive() }
//                .padding(dimensionResource(R.dimen.medium)),
//        ) {
//            HorizontalScroll(viewModel)
//        }
    }

}

@Composable
fun HorizontalScroll(
    viewModel: BookViewModel, immersiveController: ImmersiveController, padding: PaddingValues
) {
    val chapterList = viewModel.currentBook?.chapters ?: emptyList()
    val pagerState = rememberPagerState(pageCount = { chapterList.size })

    HorizontalPager(
        state = pagerState, modifier = Modifier.padding(padding).testTag("HorizontalPager")
    ) { page ->
        val chapter = chapterList[page]
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable { immersiveController.toggleImmersive() }
                .padding(dimensionResource(R.dimen.medium))
                .testTag("Column")) {
            Text(text = chapter.content)
        }
    }
}