package com.example.rickandmortysearch.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PortalGreenDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB7F38A),
    onPrimaryContainer = Color(0xFF0C2000),
    secondary = MortyYellowDeep,
    onSecondary = Color.White,
    secondaryContainer = MortyYellow,
    onSecondaryContainer = Color(0xFF1F1C00),
    tertiary = LabBlueDeep,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFB2EBFF),
    onTertiaryContainer = Color(0xFF001F27),
    background = Color(0xFFF8FBF0),
    onBackground = Color(0xFF191D16),
    surface = Color(0xFFF8FBF0),
    onSurface = Color(0xFF191D16),
    surfaceVariant = Color(0xFFDFE4D4),
    onSurfaceVariant = Color(0xFF43483D),
    outline = Color(0xFF74796C),
    outlineVariant = Color(0xFFC3C8B9),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF2F5EA),
    surfaceContainer = Color(0xFFECEFE4),
    surfaceContainerHigh = Color(0xFFE6E9DF),
    surfaceContainerHighest = Color(0xFFE1E4D9),
)

private val DarkColorScheme = darkColorScheme(
    primary = PortalGreen,
    onPrimary = Color(0xFF1A3700),
    primaryContainer = Color(0xFF2A5000),
    onPrimaryContainer = Color(0xFFB7F38A),
    secondary = Color(0xFFD6C833),
    onSecondary = Color(0xFF353100),
    secondaryContainer = Color(0xFF4D4700),
    onSecondaryContainer = MortyYellow,
    tertiary = LabBlue,
    onTertiary = Color(0xFF003542),
    tertiaryContainer = Color(0xFF004E5F),
    onTertiaryContainer = Color(0xFFB2EBFF),
    background = SpaceBlack,
    onBackground = Color(0xFFE1E4D9),
    surface = SpaceBlack,
    onSurface = Color(0xFFE1E4D9),
    surfaceVariant = Color(0xFF43483D),
    onSurfaceVariant = Color(0xFFC3C8B9),
    outline = Color(0xFF8D9285),
    outlineVariant = Color(0xFF43483D),
    surfaceContainerLowest = Color(0xFF0A0F0B),
    surfaceContainerLow = Color(0xFF171D18),
    surfaceContainer = Color(0xFF1B211C),
    surfaceContainerHigh = Color(0xFF252B26),
    surfaceContainerHighest = Color(0xFF303631),
)

@Composable
fun RickAndMortySearchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}
