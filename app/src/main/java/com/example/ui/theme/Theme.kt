package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = DeepTeal,
    onPrimary = Color.White,
    primaryContainer = SageTint,
    onPrimaryContainer = DeepTealDark,
    secondary = Terracotta,
    onSecondary = Color.White,
    secondaryContainer = TerracottaSoft,
    onSecondaryContainer = TerracottaDark,
    tertiary = AmberGold,
    onTertiary = Color.White,
    tertiaryContainer = AmberGoldSoft,
    onTertiaryContainer = Color(0xFF5A3D06),
    background = IvoryCanvas,
    onBackground = SlateInk,
    surface = IvorySurface,
    onSurface = SlateInk,
    surfaceVariant = IvoryVariant,
    onSurfaceVariant = MutedSlate,
    outline = OutlineWarm,
    outlineVariant = Color(0xFFEAE5DC),
    error = ErrorCrimson,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF7EC5C3),
    onPrimary = DeepTealDark,
    primaryContainer = SageContainerDark,
    onPrimaryContainer = Color(0xFFD1EAE8),
    secondary = Color(0xFFEFA083),
    onSecondary = Color(0xFF4A1908),
    secondaryContainer = Color(0xFF6B2D18),
    onSecondaryContainer = TerracottaSoft,
    tertiary = Color(0xFFE8BC66),
    onTertiary = Color(0xFF3E2902),
    tertiaryContainer = Color(0xFF5A3E0A),
    onTertiaryContainer = AmberGoldSoft,
    background = NightCanvas,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightVariant,
    onSurfaceVariant = NightMuted,
    outline = NightOutline,
    outlineVariant = Color(0xFF263838),
    error = Color(0xFFF29B99),
    onError = Color(0xFF540D0B)
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TEFLPathTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
