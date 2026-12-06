package com.delifar.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Layer 1: Primitive Design Tokens
 * Raw color ramps, spacing scale (4dp grid), and radii.
 */
object DeliFarPalette {
    // Brand Forest Ramp
    val Forest950 = Color(0xFF071715)
    val Forest900 = Color(0xFF0B2220)
    val Forest800 = Color(0xFF183A37)
    val Forest700 = Color(0xFF1E4B47)
    val Forest300 = Color(0xFF52B6AA)
    val Forest200 = Color(0xFF7DD3C8)
    val Forest100 = Color(0xFFD6EAE7)

    // Brand Amber Ramp
    val Amber950 = Color(0xFF3E2200)
    val Amber900 = Color(0xFF78350F)
    val Amber800 = Color(0xFF92400E)
    val Amber600 = Color(0xFFD97706)
    val Amber400 = Color(0xFFFBBF24)
    val Amber300 = Color(0xFFFCD34D)
    val Amber100 = Color(0xFFFEF3C7)
    val AmberDarkBg = Color(0xFF382507)

    // Warm Slate / Graphite Neutrals (Light)
    val Slate50 = Color(0xFFF6F5F1)
    val White = Color(0xFFFFFFFF)
    val Slate100 = Color(0xFFECEFE9)
    val Slate200 = Color(0xFFE1E6DF)
    val Slate300 = Color(0xFFD4DDD9)
    val Slate600 = Color(0xFF51605E)
    val Slate500 = Color(0xFF667572)
    val Slate900 = Color(0xFF141B1A)

    // Warm Graphite Neutrals (Dark)
    val DarkCanvas = Color(0xFF0E1413)
    val DarkSurface = Color(0xFF161E1D)
    val DarkSurfaceSubtle = Color(0xFF1E2826)
    val DarkSurfaceElevated = Color(0xFF253230)
    val DarkOutline = Color(0xFF31403D)
    val DarkTextPrimary = Color(0xFFE9F0EE)
    val DarkTextSecondary = Color(0xFFA9B8B5)
    val DarkTextMuted = Color(0xFF7E8E8B)

    // Semantic Status Ramps
    val Green700 = Color(0xFF15803D)
    val Green100 = Color(0xFFDCFCE7)
    val Green300 = Color(0xFF6EE7A0)
    val GreenDarkBg = Color(0xFF123321)

    val Blue700 = Color(0xFF1D4ED8)
    val Blue100 = Color(0xFFDBEAFE)
    val Blue300 = Color(0xFF93C5FD)
    val BlueDarkBg = Color(0xFF13284A)

    val Red700 = Color(0xFFB91C1C)
    val Red800 = Color(0xFF7F1D1D)
    val Red100 = Color(0xFFFEE2E2)
    val Red300 = Color(0xFFFCA5A5)
    val RedDarkBg = Color(0xFF3D1515)

    val Gray700 = Color(0xFF374151)
    val Gray200 = Color(0xFFE5E7EB)
    val Gray300 = Color(0xFFC4D0CD)
    val GrayDarkBg = Color(0xFF262E2D)
}

object DeliFarSpacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val section = 28.dp
    val touchTarget = 48.dp
}

object DeliFarRadius {
    val badge = 8.dp
    val control = 10.dp
    val card = 16.dp
    val sheet = 20.dp
    val pill = 999.dp
}

/**
 * Layer 2: Semantic Status & Surface Tokens
 * Automatically adapts between Light and Dark themes with >= 4.5:1 text contrast.
 */
@Immutable
data class DeliFarSemanticColors(
    val isDark: Boolean,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val neutralTag: Color,
    val neutralTagContainer: Color,
    val surfaceSubtle: Color,
    val surfaceElevated: Color,
    val textMuted: Color,
    val hairline: Color
)

val LightDeliFarSemanticColors = DeliFarSemanticColors(
    isDark = false,
    success = DeliFarPalette.Green700,
    successContainer = DeliFarPalette.Green100,
    onSuccessContainer = DeliFarPalette.Green700,
    warning = DeliFarPalette.Amber600,
    warningContainer = DeliFarPalette.Amber100,
    onWarningContainer = DeliFarPalette.Amber800,
    info = DeliFarPalette.Blue700,
    infoContainer = DeliFarPalette.Blue100,
    onInfoContainer = DeliFarPalette.Blue700,
    danger = DeliFarPalette.Red700,
    dangerContainer = DeliFarPalette.Red100,
    onDangerContainer = DeliFarPalette.Red700,
    neutralTag = DeliFarPalette.Gray700,
    neutralTagContainer = DeliFarPalette.Gray200,
    surfaceSubtle = DeliFarPalette.Slate100,
    surfaceElevated = DeliFarPalette.White,
    textMuted = DeliFarPalette.Slate500,
    hairline = DeliFarPalette.Slate300.copy(alpha = 0.65f)
)

val DarkDeliFarSemanticColors = DeliFarSemanticColors(
    isDark = true,
    success = DeliFarPalette.Green300,
    successContainer = DeliFarPalette.GreenDarkBg,
    onSuccessContainer = DeliFarPalette.Green300,
    warning = DeliFarPalette.Amber400,
    warningContainer = DeliFarPalette.AmberDarkBg,
    onWarningContainer = DeliFarPalette.Amber300,
    info = DeliFarPalette.Blue300,
    infoContainer = DeliFarPalette.BlueDarkBg,
    onInfoContainer = DeliFarPalette.Blue300,
    danger = DeliFarPalette.Red300,
    dangerContainer = DeliFarPalette.RedDarkBg,
    onDangerContainer = DeliFarPalette.Red300,
    neutralTag = DeliFarPalette.Gray300,
    neutralTagContainer = DeliFarPalette.GrayDarkBg,
    surfaceSubtle = DeliFarPalette.DarkSurfaceSubtle,
    surfaceElevated = DeliFarPalette.DarkSurfaceElevated,
    textMuted = DeliFarPalette.DarkTextMuted,
    hairline = DeliFarPalette.DarkOutline.copy(alpha = 0.75f)
)

val LocalDeliFarColors = staticCompositionLocalOf { LightDeliFarSemanticColors }
