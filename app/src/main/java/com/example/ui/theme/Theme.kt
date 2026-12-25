package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TacticalDarkColorScheme = darkColorScheme(
    primary = SignalCrimson,
    onPrimary = TextPrimary,
    primaryContainer = SignalCrimsonDark,
    onPrimaryContainer = TextPrimary,
    secondary = IonCyan,
    onSecondary = ObsidianVoid,
    secondaryContainer = IonCyanDark,
    onSecondaryContainer = TextPrimary,
    tertiary = VoltAmber,
    onTertiary = ObsidianVoid,
    tertiaryContainer = VoltAmberDark,
    onTertiaryContainer = TextPrimary,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TextSecondary,
    outline = ObsidianBorder,
    error = SignalCrimson,
    onError = TextPrimary,
)

private val TacticalShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun HundredKillTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TacticalDarkColorScheme,
        typography = AppTypography,
        shapes = TacticalShapes,
        content = content,
    )
}
