package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AppDarkColorScheme = darkColorScheme(
    primary = TealNightPrimary,
    onPrimary = Color(0xFF042428),
    primaryContainer = Color(0xFF11393E),
    onPrimaryContainer = Color(0xFFB7ECF1),
    secondary = GoldAccent,
    onSecondary = Color(0xFF281D00),
    secondaryContainer = Color(0xFF3E310D),
    onSecondaryContainer = GoldSoft,
    background = NightBackground,
    onBackground = NightTextPrimary,
    surface = NightSurface,
    onSurface = NightTextPrimary,
    surfaceVariant = NightSurfaceElevated,
    onSurfaceVariant = NightTextSecondary,
    outline = Color(0xFF33473F)
)

private val AppLightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealContainer,
    onPrimaryContainer = OnTealContainer,
    secondary = GoldAccent,
    onSecondary = Color.White,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = HeaderGoldText,
    background = WarmPaper,
    onBackground = Color(0xFF1A221E),
    surface = SurfaceCardLight,
    onSurface = Color(0xFF1A221E),
    surfaceVariant = Color(0xFFF0F3F2),
    onSurfaceVariant = Color(0xFF566562),
    outline = OutlineLight
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SadaqahQuranTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AppDarkColorScheme else AppLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
