package com.shivapanchakshara.odia.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = IndigoDeep,
    onPrimary = Color.White,
    primaryContainer = IndigoSoft,
    onPrimaryContainer = IndigoInk,
    secondary = GoldDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF5E6C0),
    onSecondaryContainer = Color(0xFF3A2E00),
    background = AshPaper,
    onBackground = InkDark,
    surface = AshPaper,
    onSurface = InkDark,
    surfaceVariant = AshSurface,
    onSurfaceVariant = InkMuted,
    surfaceContainer = AshSurface,
    outline = OutlineStone,
    outlineVariant = OutlineStone,
)

private val DarkColors = darkColorScheme(
    primary = IndigoLight,
    onPrimary = IndigoInk,
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = OnIndigoContainerDark,
    secondary = GoldLight,
    onSecondary = IndigoInk,
    secondaryContainer = Color(0xFF4A3A10),
    onSecondaryContainer = Color(0xFFFFE9AE),
    background = NightPaper,
    onBackground = NightInk,
    surface = NightPaper,
    onSurface = NightInk,
    surfaceVariant = NightSurface,
    onSurfaceVariant = NightMuted,
    surfaceContainer = NightSurface,
    outline = NightOutline,
    outlineVariant = NightOutline,
)

@Composable
fun ShivaStotramTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = StotramTypography,
        content = content,
    )
}
