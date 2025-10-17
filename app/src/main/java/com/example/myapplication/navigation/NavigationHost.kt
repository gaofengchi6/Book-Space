package com.example.myapplication.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Home
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.navigation.compose.NavHost
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.BookViewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import com.example.myapplication.R
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.screens.DownloadScreen
import com.example.myapplication.screens.Home
import com.example.myapplication.screens.ReadingScreen
import com.example.myapplication.screens.SearchScreen
import com.example.myapplication.screens.TableOfContentsScreen

/***
 * @param navController
 * Control overall App navigation
 */
@Composable
fun AppNavigation (modifier: Modifier = Modifier, navController: NavHostController){
//    val navController = rememberNavController()
    val bookViewModel : BookViewModel = viewModel ()
    NavHost(navController = navController, startDestination = NavRoutes.Home.route){
        composable(NavRoutes.TableOfContents.route) {
            val tableNavBar = listOf(
                NavBarButton(NavRoutes.Home, Icons.Filled.Home, "Home" ),
                NavBarButton(NavRoutes.Download, Icons.Filled.ArrowDropDown, "Download"),
                NavBarButton(NavRoutes.Search, Icons.Filled.Search, "Search")
            )

            TableOfContentsScreen(
                navController = navController,
                viewModel = bookViewModel,
                navBar = tableNavBar
            )
        }


        composable(NavRoutes.Home.route) {
            val homeNavBar = listOf(
                NavBarButton(NavRoutes.Home, Icons.Filled.Home, "Home" ),
                NavBarButton(NavRoutes.Download, Icons.Filled.ArrowDropDown, "Download")
            )

            Home(
                navController = navController,
                viewModel = bookViewModel,
                navBar = homeNavBar
            )
        }
        composable(NavRoutes.Download.route) {
            val downloadNavBar = listOf(
                NavBarButton(NavRoutes.Home, Icons.Filled.Home, "Home"),
                NavBarButton(NavRoutes.Download, Icons.Filled.ArrowDropDown, "Download")
            )

            DownloadScreen(
                bookViewModel = bookViewModel,
                navController = navController,
                navBar = downloadNavBar
            )
        }
        composable(NavRoutes.Reading.route) {
            val readingNavBar = listOf(
                NavBarButton(NavRoutes.Home, Icons.Filled.Home, "Home"),
                NavBarButton(NavRoutes.Download, Icons.Filled.ArrowDropDown, "Download"),
                NavBarButton(NavRoutes.TableOfContents, Icons.Filled.ArrowDropDown, "Table of contents"),
                NavBarButton(NavRoutes.Search, Icons.Filled.Search, "Search")
            )

            ReadingScreen(
                navController = navController,
                viewModel = bookViewModel,
                navBar = readingNavBar
            )

        }

        composable(NavRoutes.Search.route) {
            val searchNavBar = listOf(
                NavBarButton(NavRoutes.Home, Icons.Filled.Home, "Home"),
                NavBarButton(NavRoutes.Download, Icons.Filled.ArrowDropDown, "Download"),
                NavBarButton(NavRoutes.TableOfContents, Icons.Filled.ArrowDropDown, "Table of contents")
            )
            SearchScreen(
                navController = navController,
                viewModel = bookViewModel,
                navBar = searchNavBar
            )
        }
    }

}