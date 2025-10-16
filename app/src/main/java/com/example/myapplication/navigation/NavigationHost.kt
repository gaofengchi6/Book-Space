package com.example.myapplication.navigation

import androidx.compose.foundation.rememberScrollState
import androidx.navigation.compose.NavHost
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.BookViewModel
import androidx.compose.ui.Modifier
import com.example.myapplication.screens.DownloadScreen
import com.example.myapplication.screens.Home
import com.example.myapplication.screens.ReadingScreen
import com.example.myapplication.screens.SearchScreen
import com.example.myapplication.screens.TableOfContentsScreen


@Composable
fun AppNavigation (modifier: Modifier = Modifier){
    val navController = rememberNavController()
    val bookViewModel : BookViewModel = viewModel ()
    NavHost(navController = navController, startDestination = NavRoutes.Home.route){
        composable(NavRoutes.TableOfContents.route) {
            TableOfContentsScreen(navController = navController, viewModel = bookViewModel)
        }
        composable(NavRoutes.Home.route) {
            Home(navController = navController, viewModel = bookViewModel)
        }
        composable(NavRoutes.Download.route) {
            DownloadScreen(bookViewModel)
        }
        composable(NavRoutes.Reading.route) {
            ReadingScreen(navController,bookViewModel)
        }

        composable(NavRoutes.Search.route) {
            SearchScreen(navController = navController, viewModel= bookViewModel)
        }
    }
}