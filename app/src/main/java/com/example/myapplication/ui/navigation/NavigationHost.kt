package com.example.myapplication.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.myapplication.BookViewModel
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.ui.screens.DownloadScreen
import com.example.myapplication.ui.screens.Home
import com.example.myapplication.ui.screens.ReadingScreen
import com.example.myapplication.ui.screens.SearchScreen
import com.example.myapplication.ui.screens.TableOfContentsScreen
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.myapplication.R
import com.example.myapplication.tts.TtsViewModel
import com.example.myapplication.SearchViewModel

/***
 * @param navController
 * Control overall App navigation
 */
@Composable
fun AppNavigation (modifier: Modifier = Modifier, navController: NavHostController){
//    val navController = rememberNavController()
    val bookViewModel : BookViewModel =  hiltViewModel()
    val searchViewModel: SearchViewModel = hiltViewModel()
    val ttsViewModel : TtsViewModel = hiltViewModel()
    NavHost(navController = navController, startDestination = NavRoutes.Home.route){
        composable(NavRoutes.TableOfContents.route) {
            val tableNavBar = listOf(
                NavBarButton(NavRoutes.Home, Icons.Filled.Home, stringResource(R.string.nav_home)),
                NavBarButton(NavRoutes.Download, Icons.Filled.ArrowDropDown, stringResource(R.string.nav_download)
                ),
                NavBarButton(NavRoutes.Search, Icons.Filled.Search, stringResource(R.string.nav_search))
            )

            TableOfContentsScreen(
                navController = navController,
                viewModel = bookViewModel,
                navBar = tableNavBar
            )
        }


        composable(NavRoutes.Home.route) {
            val homeNavBar = listOf(
                NavBarButton(NavRoutes.Home, Icons.Filled.Home, stringResource(R.string.nav_home).toString()),
                NavBarButton(NavRoutes.Download, Icons.Filled.ArrowDropDown, stringResource(R.string.nav_download).toString())
            )

            Home(
                navController = navController,
                viewModel = bookViewModel,
                navBar = homeNavBar
            )
        }
        composable(NavRoutes.Download.route) {
            val downloadNavBar = listOf(
                NavBarButton(NavRoutes.Home, Icons.Filled.Home, stringResource(R.string.nav_home).toString()),
                NavBarButton(NavRoutes.Download, Icons.Filled.ArrowDropDown, stringResource(R.string.nav_download).toString())
            )

            DownloadScreen(
                bookViewModel = bookViewModel,
                navController = navController,
                navBar = downloadNavBar
            )
        }
        composable(NavRoutes.Reading.route) {
            val readingNavBar = listOf(
                NavBarButton(NavRoutes.Home, Icons.Filled.Home, stringResource(R.string.nav_home).toString()),
                NavBarButton(NavRoutes.Download, Icons.Filled.ArrowDropDown, stringResource(R.string.nav_download).toString()),
                NavBarButton(NavRoutes.TableOfContents, Icons.Filled.ArrowDropDown, stringResource(R.string.nav_table_of_contents).toString()),
                NavBarButton(NavRoutes.Search, Icons.Filled.Search, stringResource(R.string.nav_search).toString())
            )

            ReadingScreen(
                navController = navController,
                viewModel = bookViewModel,
                ttsViewModel = ttsViewModel,
                navBar = readingNavBar
            )

        }

        composable(NavRoutes.Search.route) {
            val searchNavBar = listOf(
                NavBarButton(NavRoutes.Home, Icons.Filled.Home, stringResource(R.string.nav_home).toString()),
                NavBarButton(NavRoutes.Download, Icons.Filled.ArrowDropDown, stringResource(R.string.nav_download).toString()),
                NavBarButton(NavRoutes.TableOfContents, Icons.Filled.ArrowDropDown,
                    R.string.nav_table_of_contents.toString()
                )
            )
            SearchScreen(
                navController = navController,
                bookViewModel = bookViewModel,
                searchViewModel = searchViewModel,
                navBar = searchNavBar
            )
        }
    }

}