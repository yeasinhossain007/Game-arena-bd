package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GameArenaColorScheme = darkColorScheme(
    primary = CyberPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF321A68),
    onPrimaryContainer = Color(0xFFE2D9FF),
    secondary = NeonCyan,
    onSecondary = Color(0xFF00363D),
    secondaryContainer = Color(0xFF004F58),
    onSecondaryContainer = Color(0xFF97F0FF),
    tertiary = CyberVolt,
    onTertiary = Color(0xFF283800),
    tertiaryContainer = Color(0xFF3F5500),
    onTertiaryContainer = Color(0xFFD6FF75),
    background = ArenaDarkBg,
    onBackground = TextPrimary,
    surface = ArenaSurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = ArenaSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = ArenaBorder,
    error = NeonRose,
    onError = Color(0xFF601410)
)

@Composable
fun GameArenaBDTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GameArenaColorScheme,
        typography = Typography,
        content = content
    )
}
