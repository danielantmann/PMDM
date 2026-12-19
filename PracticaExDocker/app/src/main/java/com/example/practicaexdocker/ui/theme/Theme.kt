package com.example.practicaexdocker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = FarmaBlue,
    onPrimary = FarmaWhite,
    primaryContainer = FarmaBlueLight,
    onPrimaryContainer = FarmaBlueDark,

    secondary = FarmaGreen,
    onSecondary = FarmaWhite,
    secondaryContainer = FarmaGreenLight,
    onSecondaryContainer = FarmaGreenDark,

    tertiary = FarmaAmber,
    onTertiary = FarmaBlack,

    background = FarmaGray,
    onBackground = FarmaBlack,
    surface = FarmaWhite,
    onSurface = FarmaBlack,
    surfaceVariant = FarmaGrayVariant,
    onSurfaceVariant = FarmaGrayText,

    error = FarmaError,
    onError = FarmaOnError
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF90CAF9),
    onPrimary = Color(0xFF003062),
    primaryContainer = Color(0xFF1565C0),
    onPrimaryContainer = Color(0xFFD6E4FF),

    secondary = Color(0xFFA5D6A7),
    onSecondary = Color(0xFF003910),
    secondaryContainer = Color(0xFF2E7D32),
    onSecondaryContainer = Color(0xFFC8E6C9),

    tertiary = Color(0xFFFFD54F),
    onTertiary = Color(0xFF3E2E00),

    background = Color(0xFF1A1A1A),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFFC4C4C4),

    error = Color(0xFFFF8A80),
    onError = Color(0xFF690005)
)

@Composable
fun PracticaExDockerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // false para ver siempre tu paleta (true usaría colores del wallpaper en Android 12+)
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