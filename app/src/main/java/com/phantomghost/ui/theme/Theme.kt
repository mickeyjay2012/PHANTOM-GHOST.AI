package com.phantomghost.ui.theme

import android.app.Activity
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val PhantomColorScheme = darkColorScheme(
    primary = Color(0xFFA78BFA),
    onPrimary = Color(0xFF100A20),
    secondary = Color(0xFF6EE7F9),
    background = Color(0xFF090B14),
    surface = Color(0xFF141527),
    onBackground = Color(0xFFF7F5FF),
    onSurface = Color(0xFFF7F5FF)
)

@Composable
fun PhantomGhostTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    SideEffect {
        val window = (view.context as Activity).window
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
    }

    MaterialTheme(colorScheme = PhantomColorScheme, typography = Typography(), content = content)
}
