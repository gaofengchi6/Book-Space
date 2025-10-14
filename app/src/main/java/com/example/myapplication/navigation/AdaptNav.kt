package com.example.myapplication.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.myapplication.models.NavBarButton
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import com.example.myapplication.ui.components.AdaptiveNavigationBar
import androidx.compose.material3.adaptive

@Composable
fun AdaptNavigationBar(
    navController: NavController,
    items: List<NavBarButton>,
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
){

}