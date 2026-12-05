package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val FuturisticDarkColorScheme = darkColorScheme(
    primary = ElectricPurple,
    onPrimary = Color(0xFF090412),
    primaryContainer = PurpleGlowContainer,
    onPrimaryContainer = Color(0xFFE9D5FF),
    secondary = CyberCyanBright,
    onSecondary = Color(0xFF02161B),
    secondaryContainer = CyanGlowContainer,
    onSecondaryContainer = Color(0xFFCFFAFE),
    tertiary = AmberPro,
    onTertiary = Color(0xFF1A1000),
    tertiaryContainer = Color(0xFF332200),
    onTertiaryContainer = Color(0xFFFDE68A),
    background = ObsidianBlack,
    onBackground = InkPrimary,
    surface = VoidSurface,
    onSurface = InkPrimary,
    surfaceVariant = CarbonCard,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = VoidSurface,
    surfaceContainer = CarbonCard,
    surfaceContainerHigh = ElevatedGlass,
    surfaceContainerHighest = Color(0xFF21213E),
    outline = GlassBorder,
    outlineVariant = Color(0xFF1C1C34),
    error = RoseError,
    onError = Color(0xFF24030B),
    errorContainer = Color(0xFF3E0A17),
    onErrorContainer = Color(0xFFFFD6DF),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AiToolHubTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = FuturisticDarkColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content,
    )
}
