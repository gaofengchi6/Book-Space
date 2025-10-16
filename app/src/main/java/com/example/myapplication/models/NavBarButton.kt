package com.example.myapplication.models

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.myapplication.navigation.NavRoutes

data class NavBarButton(
    val route: NavRoutes,
    val icon: ImageVector,
    // name of button, display in hover
    val name: String
)