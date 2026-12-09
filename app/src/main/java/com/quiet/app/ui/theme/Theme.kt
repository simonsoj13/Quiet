package com.quiet.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Calm, soft palette – deliberately not aggressive or high-contrast
private val QuietLightColors = lightColorScheme(
    primary = Color(0xFF5B7C99),          // soft blue-grey
    onPrimary = Color.White,
    secondaryContainer = Color(0xFFE8EEF2),
    onSecondaryContainer = Color(0xFF2C3E50),
    background = Color(0xFFF7F9FB),
    surface = Color.White,
    surfaceVariant = Color(0xFFEEF2F5),
    onSurface = Color(0xFF1A1C1E),
    onSurfaceVariant = Color(0xFF5C6670)
)

private val QuietDarkColors = darkColorScheme(
    primary = Color(0xFF8BA3B8),
    onPrimary = Color(0xFF0D1B2A),
    secondaryContainer = Color(0xFF2A3540),
    onSecondaryContainer = Color(0xFFD0D8E0),
    background = Color(0xFF12181E),
    surface = Color(0xFF1A2229),
    surfaceVariant = Color(0xFF24303A),
    onSurface = Color(0xFFE8EEF2),
    onSurfaceVariant = Color(0xFFA0AAB4)
)

@Composable
fun QuietTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) QuietDarkColors else QuietLightColors

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
