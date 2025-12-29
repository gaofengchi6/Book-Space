package com.example.myapplication.ui.navigation

sealed class NavRoutes(val route: String) {
    object Home : NavRoutes("home")
    object Download : NavRoutes("download")
    object TableOfContents : NavRoutes("table_of_contents")
    object Search : NavRoutes("search")
    object Reading : NavRoutes("reading")
}