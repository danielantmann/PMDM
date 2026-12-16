package com.example.pokeapi.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = PokedexRed,
    onPrimary = PokedexWhite,
    primaryContainer = PokedexRedLight,
    onPrimaryContainer = PokedexRedDark,

    secondary = PokedexYellow,
    onSecondary = PokedexBlack,
    secondaryContainer = PokedexYellowLight,
    onSecondaryContainer = PokedexBlack,

    tertiary = PokedexYellowDark,
    onTertiary = PokedexBlack,

    background = PokedexGray,
    onBackground = PokedexBlack,
    surface = PokedexWhite,
    onSurface = PokedexBlack,
    surfaceVariant = PokedexGrayVariant,
    onSurfaceVariant = PokedexGrayText,

    error = Color(0xFFBA1A1A),
    onError = PokedexWhite
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF8A80),
    onPrimary = Color(0xFF690005),
    primaryContainer = Color(0xFF93000A),
    onPrimaryContainer = Color(0xFFFFDAD6),

    secondary = Color(0xFFFFE082),
    onSecondary = Color(0xFF3E2E00),
    secondaryContainer = Color(0xFF5A4300),
    onSecondaryContainer = Color(0xFFFFE082),

    background = Color(0xFF1A1A1A),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFE6E1E5)
)

@Composable
fun PokeapiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // false para que se vean tus colores Pokédex (true usaría los del wallpaper)
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}