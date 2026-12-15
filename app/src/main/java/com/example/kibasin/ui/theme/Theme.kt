package com.example.kibasin.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightScheme = lightColorScheme(
    primary = Color(0xFFF2B705),
    onPrimary = Color(0xFF2A2400),
    primaryContainer = Color(0xFFFFE86B),
    onPrimaryContainer = Color(0xFF332B00),
    secondary = Color(0xFF5B3FBF),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9E0FF),
    onSecondaryContainer = Color(0xFF24105E),
    tertiary = Color(0xFF9AA500),
    onTertiary = Color.White,
    background = Color(0xFFFFFBEA),
    onBackground = Color(0xFF2A2618),
    surface = Color.White,
    onSurface = Color(0xFF2A2618),
    surfaceVariant = Color(0xFFFFF1BD),
    onSurfaceVariant = Color(0xFF5E5530),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFFDF3),
    surfaceContainer = Color(0xFFFFF8DA),
    surfaceContainerHigh = Color(0xFFFFF3C4),
    surfaceContainerHighest = Color(0xFFFFEEA8),
    outline = Color(0xFFD9C77A),
    outlineVariant = Color(0xFFEFE2A6),
    error = Color(0xFFD93B3B),
    onError = Color.White
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFFFD43B),
    onPrimary = Color(0xFF3A2F00),
    primaryContainer = Color(0xFF5C4A00),
    onPrimaryContainer = Color(0xFFFFE98A),
    secondary = Color(0xFFC6B6FF),
    onSecondary = Color(0xFF2E1A7A),
    secondaryContainer = Color(0xFF45308F),
    onSecondaryContainer = Color(0xFFE9E0FF),
    tertiary = Color(0xFFD9E021),
    onTertiary = Color(0xFF2A2618),
    background = Color(0xFF16140C),
    onBackground = Color(0xFFF3EDD6),
    surface = Color(0xFF211E12),
    onSurface = Color(0xFFF3EDD6),
    surfaceVariant = Color(0xFF3A3520),
    onSurfaceVariant = Color(0xFFD5CBA0),
    surfaceContainerLowest = Color(0xFF110F08),
    surfaceContainerLow = Color(0xFF1A170C),
    surfaceContainer = Color(0xFF221F12),
    surfaceContainerHigh = Color(0xFF2A2615),
    surfaceContainerHighest = Color(0xFF322D19),
    outline = Color(0xFF7A6F3C),
    outlineVariant = Color(0xFF4A4224),
    error = Color(0xFFFF8A8A),
    onError = Color(0xFF410002)
)

private val KibasinShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun KibasinTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val colorScheme = if (darkTheme) DarkScheme else LightScheme
    val kibasColors = if (darkTheme) DarkKibasinColors else LightKibasinColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            // Header kuning (terang) -> ikon status bar gelap; header gelap -> ikon terang
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalKibasinColors provides kibasColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KibasinTypography,
            shapes = KibasinShapes,
            content = content
        )
    }
}
