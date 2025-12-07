package com.example.myapplication.models

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.myapplication.ui.navigation.NavRoutes

/***
 * Represent a button for the navigation bar
 * @property route The navigation route to a screen
 * @property icon The icon we give to represent the button
 * @property name The name of the button
 */
data class NavBarButton(
    val route: NavRoutes,
    val icon: ImageVector,
    // name of button
    val name: String
)