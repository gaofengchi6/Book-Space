package com.example.myapplication.navigation

import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.BookViewModel
import com.example.myapplication.screens.TableOfContentsScreen


@Composable
fun AppNavigation (){
    val navController = rememberNavController()
    val bookViewModel : BookViewModel = viewModel ()
    NavHost(navController = navController, startDestination = NavRoutes.Home.route){
        composable(NavRoutes.TableOfContents.route) {
            TableOfContentsScreen(navController = navController, viewModel = bookViewModel)
        }

        // To be completed
    }
}