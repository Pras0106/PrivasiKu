package com.privasiku.presentation.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Cyan500,
    onPrimary = Slate950,
    primaryContainer = Slate800,
    onPrimaryContainer = PureWhite,
    secondary = Indigo500,
    onSecondary = Slate950,
    background = Slate900,
    onBackground = PureWhite,
    surface = Slate800,
    onSurface = PureWhite,
    surfaceVariant = Slate700,
    onSurfaceVariant = Slate300,
    error = Crimson500,
    onError = PureWhite
)

@Composable
fun PrivasiKuTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = Slate900.toArgb()
                window.navigationBarColor = Slate900.toArgb()
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
