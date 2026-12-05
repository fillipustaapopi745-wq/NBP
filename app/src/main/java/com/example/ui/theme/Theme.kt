package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalIsDarkTheme = staticCompositionLocalOf { false }

private val NamBuildDarkColorScheme = darkColorScheme(
    primary = LimeAccent,
    onPrimary = OnLimeDark,
    primaryContainer = LimeAccentSoft,
    onPrimaryContainer = LimeAccent,
    secondary = StatusEmeraldDark,
    onSecondary = OnLimeDark,
    secondaryContainer = SlateCardElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = StatusSky,
    onTertiary = OnLimeDark,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateCardElevated,
    outline = SlateBorder,
    outlineVariant = SlateBorder,
    error = StatusRoseDark,
    onError = OnLimeDark
)

private val NamBuildLightColorScheme = lightColorScheme(
    primary = LimeAccent,
    onPrimary = OnLimeDark,
    primaryContainer = LimeContainerLight,
    onPrimaryContainer = LimeAccentTextLight,
    secondary = StatusEmeraldLight,
    onSecondary = LightSurface,
    secondaryContainer = LightSurfaceMuted,
    onSecondaryContainer = LightTextPrimary,
    tertiary = StatusSky,
    onTertiary = OnLimeDark,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceMuted,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceMuted,
    outline = LightBorder,
    outlineVariant = LightBorder,
    error = StatusRoseLight,
    onError = LightSurface
)

val NamBuildShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NamBuildTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NamBuildDarkColorScheme else NamBuildLightColorScheme
    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NamBuildTypography,
            shapes = NamBuildShapes,
            content = content
        )
    }
}
