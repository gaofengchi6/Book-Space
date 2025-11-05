package com.example.myapplication.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.myapplication.models.NavBarButton
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Companion.Compact
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Companion.Expanded
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Companion.Medium


/**
 * Adaptive navigation bar that switches between bottom navigation and navigation rail
 * based on the window size class.
 * @param navController Our navigation controller to handle destinations navigation
 * @param items List that represent the items inside of the adapt navbar
 * @param windowWidth The window width size class that determines the navigation layout

 */

@Composable
fun AdaptNavigationBar(
    navController: NavController,
    items: List<NavBarButton>,
    windowWidth: WindowWidthSizeClass
) {
    val stackBack by navController.currentBackStackEntryAsState()
    val currentRoute = stackBack?.destination?.route



    when (windowWidth) {
        Compact, Medium -> {
            // on bottom bar when screen is medium, compact size
          BottomNavigationBar(navController, items, currentRoute)
        }

        Expanded -> {
            // if screen wide, bar on side
            NavigationRailBar(navController, items, currentRoute)
        }
    }
}


/**
 * Bottom navigation bar displayed at the bottom of the screen for compact and medium screen sizes.
 * @param currentRoute The current destination route to determine which item is selected
 * @param navController Our navigation controller to handle destinations navigation
 * @param items List that represent the items inside of the adapt navbar
 *
 */
// composable for bottom bar
@Composable
fun BottomNavigationBar(navController: NavController, items: List<NavBarButton>, currentRoute: String?){
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route.route,
                onClick = { navController.navigate(item.route.route) },
                icon = { Icon(item.icon, contentDescription = item.name) },
                label = { Text(item.name) }
            )
        }
    }
}

/**

 * Navigation rail displayed at the side of the screen for expanded screen sizes.
 * @param currentRoute The current destination route to determine which item is selected
 * @param navController Our navigation controller to handle destinations navigation
 * @param items List that represent the items inside of the adapt navbar
 *
 */
// composable for side bar
@Composable
fun NavigationRailBar(
    navController: NavController,
    items: List<NavBarButton>,
    currentRoute: String?
) {
    NavigationRail {
        items.forEach { item ->
            NavigationRailItem(
                selected = currentRoute == item.route.route,
                onClick = { navController.navigate(item.route.route) },
                icon = { Icon(item.icon, contentDescription = item.name) },
                label = { Text(item.name) }
            )
        }
    }
}


