package com.example.myapplication.utility

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

@Composable
fun rememberImmersiveController(): ImmersiveController {
    val context = LocalContext.current
    val activity = context as Activity
    val view = LocalView.current
    var isImmersive by remember { mutableStateOf(false) }

    val controller = remember(activity, view) {
        ImmersiveController(activity, view) { newValue ->
            isImmersive = newValue
        }
    }

    controller.isImmersiveState = isImmersive
    return controller
}
/***
 * Used to control the behavior of system bars and bottom bars of the app
 */
class ImmersiveController(
    private val activity: Activity,
    private val view: android.view.View,
    private val onImmersiveChanged: (Boolean) -> Unit
) {
    private val controller = WindowInsetsControllerCompat(activity.window, view)
    var isImmersiveState by mutableStateOf(false)
    private var isImmersive = false

    fun enterImmersive() {
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        isImmersive = true
        isImmersiveState = true
        onImmersiveChanged(true)
    }

    fun exitImmersive() {
        controller.show(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
        isImmersive = false
        isImmersiveState = false
        onImmersiveChanged(false)
    }

    fun toggleImmersive() {
        if (isImmersive) exitImmersive() else enterImmersive()
    }
}