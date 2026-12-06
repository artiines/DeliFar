package com.delifar.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Backwards-compatible brand color aliases
val ForestPrimary = DeliFarPalette.Forest800
val ForestContainer = DeliFarPalette.Forest100
val AmberAccent = DeliFarPalette.Amber600
val AmberContainer = DeliFarPalette.Amber100
val TerracottaError = DeliFarPalette.Red700
val TerracottaContainer = DeliFarPalette.Red100
val SlateSurface = DeliFarPalette.Slate50
val CardWhite = DeliFarPalette.White
val InkPrimary = DeliFarPalette.Slate900
val InkSecondary = DeliFarPalette.Slate600
val OutlineSubtle = DeliFarPalette.Slate300

val SuccessGreen = DeliFarPalette.Green700
val SuccessContainer = DeliFarPalette.Green100
val InfoBlue = DeliFarPalette.Blue700
val InfoContainer = DeliFarPalette.Blue100

private val LightColors = lightColorScheme(
    primary = DeliFarPalette.Forest800,
    onPrimary = Color.White,
    primaryContainer = DeliFarPalette.Forest100,
    onPrimaryContainer = DeliFarPalette.Forest900,
    secondary = DeliFarPalette.Amber600,
    onSecondary = Color.White,
    secondaryContainer = DeliFarPalette.Amber100,
    onSecondaryContainer = DeliFarPalette.Amber950,
    tertiary = DeliFarPalette.Blue700,
    onTertiary = Color.White,
    tertiaryContainer = DeliFarPalette.Blue100,
    onTertiaryContainer = Color(0xFF1E3A8A),
    background = DeliFarPalette.Slate50,
    onBackground = DeliFarPalette.Slate900,
    surface = DeliFarPalette.White,
    onSurface = DeliFarPalette.Slate900,
    surfaceVariant = DeliFarPalette.Slate100,
    onSurfaceVariant = DeliFarPalette.Slate600,
    outline = DeliFarPalette.Slate300,
    outlineVariant = DeliFarPalette.Slate200,
    error = DeliFarPalette.Red700,
    onError = Color.White,
    errorContainer = DeliFarPalette.Red100,
    onErrorContainer = DeliFarPalette.Red800
)

private val DarkColors = darkColorScheme(
    primary = DeliFarPalette.Forest200,
    onPrimary = Color(0xFF0A2421),
    primaryContainer = DeliFarPalette.Forest700,
    onPrimaryContainer = DeliFarPalette.Forest100,
    secondary = DeliFarPalette.Amber400,
    onSecondary = DeliFarPalette.Amber950,
    secondaryContainer = DeliFarPalette.AmberDarkBg,
    onSecondaryContainer = DeliFarPalette.Amber100,
    tertiary = DeliFarPalette.Blue300,
    onTertiary = Color(0xFF0C1E3A),
    tertiaryContainer = DeliFarPalette.BlueDarkBg,
    onTertiaryContainer = DeliFarPalette.Blue100,
    background = DeliFarPalette.DarkCanvas,
    onBackground = DeliFarPalette.DarkTextPrimary,
    surface = DeliFarPalette.DarkSurface,
    onSurface = DeliFarPalette.DarkTextPrimary,
    surfaceVariant = DeliFarPalette.DarkSurfaceSubtle,
    onSurfaceVariant = DeliFarPalette.DarkTextSecondary,
    outline = DeliFarPalette.DarkOutline,
    outlineVariant = Color(0xFF24302E),
    error = DeliFarPalette.Red300,
    onError = Color(0xFF5A0B0B),
    errorContainer = DeliFarPalette.RedDarkBg,
    onErrorContainer = DeliFarPalette.Red100
)

private val DeliFarTypography = Typography(
    displaySmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.15).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

private val DeliFarShapes = Shapes(
    extraSmall = RoundedCornerShape(DeliFarRadius.badge),
    small = RoundedCornerShape(DeliFarRadius.control),
    medium = RoundedCornerShape(DeliFarRadius.card),
    large = RoundedCornerShape(DeliFarRadius.sheet),
    extraLarge = RoundedCornerShape(24.dp)
)

fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

object DeliFarThemeTokens {
    val colors: DeliFarSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalDeliFarColors.current
}

@Composable
fun DeliFarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val semanticColors = if (darkTheme) DarkDeliFarSemanticColors else LightDeliFarSemanticColors
    CompositionLocalProvider(LocalDeliFarColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DeliFarTypography,
            shapes = DeliFarShapes,
            content = content
        )
    }
}
