package com.civilcalc.pro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF0D1117)
val SurfaceDark = Color(0xFF161B22)
val SurfaceCard = Color(0xFF1E2631)
val SurfaceKey = Color(0xFF212936)
val SurfaceKeyAlt = Color(0xFF1A2230)
val BorderSubtle = Color(0xFF2D3748)

val CyanAccent = Color(0xFF38BDF8)
val CyanMuted = Color(0xFF0C4A6E)
val AmberAccent = Color(0xFFF59E0B)
val AmberMuted = Color(0xFF451A03)
val EmeraldAccent = Color(0xFF34D399)
val RoseAccent = Color(0xFFFB7185)

val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)

private val CivilDarkColorScheme = darkColorScheme(
    primary = CyanAccent,
    onPrimary = Color(0xFF082F49),
    secondary = AmberAccent,
    onSecondary = Color(0xFF451A03),
    tertiary = EmeraldAccent,
    background = BgDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle
)

@Composable
fun CivilCalcTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CivilDarkColorScheme,
        content = content
    )
}
