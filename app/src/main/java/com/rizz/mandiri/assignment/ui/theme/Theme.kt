package com.rizz.mandiri.assignment.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CinematicDarkColorScheme = darkColorScheme(
    primary = NetflixRed,
    onPrimary = OnPrimaryWhite,
    primaryContainer = NetflixRedDark,
    onPrimaryContainer = OnPrimaryWhite,
    secondary = SilverGrey,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SurfaceVariantDark,
    onSecondaryContainer = OnSurfaceLight,
    tertiary = WarmAmber,
    onTertiary = OnTertiaryDark,
    background = BackgroundDark,
    onBackground = OnBackgroundLight,
    surface = SurfaceDark,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantLight,
    error = ErrorRed,
    onError = OnErrorDark,
    outline = OnSurfaceVariantLight
)

@Composable
fun MandiriAssignmentTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val insetsController = WindowCompat.getInsetsController(window, view)
            // Dark background — use light (white) status bar icons
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = CinematicDarkColorScheme,
        typography = Typography,
        shapes = MovieShapes,
        content = content
    )
}