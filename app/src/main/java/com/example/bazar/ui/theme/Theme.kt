package com.example.bazar.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = DarkGreenHeader,
    onPrimary = Color.White,
    primaryContainer = DarkCardSelectedBg,
    onPrimaryContainer = DarkTextPrimary,
    secondary = DarkAccentGreen,
    onSecondary = DarkNavySlate,
    background = DarkScreenBackground,
    surface = DarkCardUnselectedBg,
    surfaceVariant = DarkCardUnselectedBorder,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkCardUnselectedBorder,
)

private val LightColorScheme = lightColorScheme(
    primary = DarkGreenHeader,
    onPrimary = Color.White,
    primaryContainer = CardSelectedBg,
    onPrimaryContainer = TextPrimary,
    secondary = AccentCheckGreen,
    onSecondary = Color.White,
    background = ScreenBackground,
    surface = CardUnselectedBg,
    surfaceVariant = CardUnselectedBorder,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline = CardUnselectedBorder
)

@Composable
fun BazarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

object BazarThemeColors {
    val screenBackground: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.background

    val cardUnselectedBg: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.surface

    val cardSelectedBg: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.primaryContainer

    val cardUnselectedBorder: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.outline

    val cardSelectedBorder: Color
        @Composable
        @ReadOnlyComposable
        get() = if (MaterialTheme.colorScheme.background == DarkScreenBackground) DarkCardSelectedBorder else CardSelectedBorder

    val textPrimary: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.onBackground

    val textSecondary: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.onSurfaceVariant

    val headerBg: Color
        @Composable
        @ReadOnlyComposable
        get() = if (MaterialTheme.colorScheme.background == DarkScreenBackground) DarkHeaderBg else DarkGreenHeader

    val navBg: Color
        @Composable
        @ReadOnlyComposable
        get() = if (MaterialTheme.colorScheme.background == DarkScreenBackground) DarkNavBg else DarkGreenHeader

    val navSelectedPill: Color
        @Composable
        @ReadOnlyComposable
        get() = if (MaterialTheme.colorScheme.background == DarkScreenBackground) DarkNavSelectedPill else NavSelectedPill

    val quantityText: Color
        @Composable
        @ReadOnlyComposable
        get() = if (MaterialTheme.colorScheme.background == DarkScreenBackground) DarkAccentGreen else MainTeal

    val accent: Color
        @Composable
        @ReadOnlyComposable
        get() = if (MaterialTheme.colorScheme.background == DarkScreenBackground) DarkAccentGreen else MainTeal
}
