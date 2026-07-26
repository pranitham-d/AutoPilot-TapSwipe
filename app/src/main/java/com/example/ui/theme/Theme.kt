package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val CleanMinimalColorScheme = lightColorScheme(
    primary = MinimalPurplePrimary,
    onPrimary = MinimalPurpleOnPrimary,
    primaryContainer = MinimalPurpleContainer,
    onPrimaryContainer = MinimalPurpleOnContainer,
    secondary = MinimalBlueSecondary,
    onSecondary = Color.White,
    secondaryContainer = MinimalBlueContainer,
    onSecondaryContainer = MinimalBlueOnContainer,
    tertiary = MinimalRedTertiary,
    tertiaryContainer = MinimalRedContainer,
    onTertiaryContainer = MinimalRedOnContainer,
    background = MinimalBackground,
    onBackground = MinimalOnBackground,
    surface = MinimalSurface,
    onSurface = MinimalOnSurface,
    surfaceVariant = MinimalSurfaceVariant,
    onSurfaceVariant = MinimalOnSurfaceVariant,
    outline = MinimalOutline
)

private val CleanMinimalDarkColorScheme = darkColorScheme(
    primary = MinimalPurpleContainer,
    onPrimary = MinimalPurpleOnContainer,
    primaryContainer = MinimalPurplePrimary,
    onPrimaryContainer = Color.White,
    secondary = MinimalBlueContainer,
    onSecondary = MinimalBlueOnContainer,
    secondaryContainer = MinimalBlueSecondary,
    onSecondaryContainer = Color.White,
    tertiary = MinimalRedContainer,
    onTertiary = MinimalRedOnContainer,
    background = Color(0xFF141218),
    onBackground = Color(0xFFE6E0E9),
    surface = Color(0xFF1D1B20),
    onSurface = Color(0xFFE6E0E9),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF938F96)
)

@Composable
fun AutoClickRpaTheme(
    darkTheme: Boolean = false, // Clean Minimalism light theme by default
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> CleanMinimalDarkColorScheme
        else -> CleanMinimalColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
