package com.vireon.customs.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF5B7CFF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF3A5FE8),
    onPrimaryContainer = Color(0xFFE0E7FF),

    secondary = Color(0xFF22C55E),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFF1AA34A),
    onSecondaryContainer = Color(0xFFE0F5E9),

    tertiary = Color(0xFFF59E0B),
    onTertiary = Color(0xFF000000),
    tertiaryContainer = Color(0xFFD97706),
    onTertiaryContainer = Color(0xFFFEF3C7),

    error = Color(0xFFEF4444),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFDC2626),
    onErrorContainer = Color(0xFFFEE2E2),

    background = Color(0xFF0B0C0F),
    onBackground = Color(0xFFE7E9EE),

    surface = Color(0xFF111316),
    onSurface = Color(0xFFE7E9EE),
    surfaceVariant = Color(0xFF1D222B),
    onSurfaceVariant = Color(0xFFA8B3CF),

    outline = Color(0xFF1D222B),
    outlineVariant = Color(0xFF2A3345)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF5B7CFF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E3A8A),

    secondary = Color(0xFF22C55E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCFCE7),
    onSecondaryContainer = Color(0xFF166534),

    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF1A1C1E),

    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1C1E)
)

@Composable
fun CustomsProTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CustomsTypography,
        shapes = CustomsShapes,
        content = content
    )
}