package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EspressoInk,
    onPrimary = ChampagneGold,
    primaryContainer = SoftGoldTint,
    onPrimaryContainer = EspressoInk,
    secondary = BurnishedGold,
    onSecondary = PureSilk,
    secondaryContainer = SoftRoseTint,
    onSecondaryContainer = RosewoodAccent,
    tertiary = RosewoodAccent,
    onTertiary = PureSilk,
    background = AlabasterCanvas,
    onBackground = EspressoInk,
    surface = AlabasterCanvas,
    onSurface = EspressoInk,
    surfaceVariant = WarmIvory,
    onSurfaceVariant = WarmStoneText,
    surfaceContainerLowest = PureSilk,
    surfaceContainerLow = WarmIvory,
    surfaceContainer = WarmIvory,
    outline = SandDivider,
    outlineVariant = SandDivider,
    error = ErrorCrimson,
    onError = PureSilk,
    errorContainer = ErrorCrimsonBg,
    onErrorContainer = ErrorCrimson
)

private val DarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = EspressoInk,
    primaryContainer = EspressoElevated,
    onPrimaryContainer = ChampagneGold,
    secondary = SoftGoldTint,
    onSecondary = EspressoInk,
    secondaryContainer = RosewoodAccent,
    onSecondaryContainer = PureSilk,
    tertiary = RosewoodAccent,
    onTertiary = PureSilk,
    background = EspressoInk,
    onBackground = AlabasterCanvas,
    surface = EspressoSurface,
    onSurface = AlabasterCanvas,
    surfaceVariant = EspressoElevated,
    onSurfaceVariant = SoftGoldTint,
    surfaceContainerLowest = EspressoInk,
    surfaceContainerLow = EspressoSurface,
    surfaceContainer = EspressoElevated,
    outline = EspressoElevated,
    outlineVariant = EspressoElevated,
    error = ErrorCrimsonBg,
    onError = ErrorCrimson,
    errorContainer = ErrorCrimson,
    onErrorContainer = ErrorCrimsonBg
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MrSinghTheme(
    darkTheme: Boolean = false,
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
