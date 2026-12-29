package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

private val SamDarkColorScheme = darkColorScheme(
    primary = CyanPrimary,
    onPrimary = CosmicVoid,
    primaryContainer = CyanContainer,
    onPrimaryContainer = CyanPrimary,
    secondary = CyanSecondary,
    onSecondary = CosmicVoid,
    secondaryContainer = CosmicSurfaceElevated,
    onSecondaryContainer = StarlightWhite,
    tertiary = NebulaViolet,
    onTertiary = StarlightWhite,
    background = CosmicVoid,
    onBackground = StarlightWhite,
    surface = CosmicNavy,
    onSurface = StarlightWhite,
    surfaceVariant = CosmicSurface,
    onSurfaceVariant = StarlightSlate,
    surfaceContainerLowest = CosmicVoid,
    surfaceContainerLow = CosmicNavy,
    surfaceContainer = CosmicSurface,
    surfaceContainerHigh = CosmicSurfaceElevated,
    surfaceContainerHighest = CosmicBorder,
    outline = CosmicBorder,
    outlineVariant = CosmicBorderGlow,
    error = CrimsonAlert,
    onError = StarlightWhite
)

private val SamShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

data class CosmicVisualConfig(
    val glowIntensity: Float = 0.85f,
    val reducedMotion: Boolean = false,
    val isTamil: Boolean = false
)

val LocalCosmicConfig = staticCompositionLocalOf { CosmicVisualConfig() }

@Composable
fun SamClubTheme(
    isTamil: Boolean = false,
    glowIntensity: Float = 0.85f,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalCosmicConfig provides CosmicVisualConfig(
            glowIntensity = glowIntensity.coerceIn(0f, 1f),
            reducedMotion = reducedMotion,
            isTamil = isTamil
        )
    ) {
        MaterialTheme(
            colorScheme = SamDarkColorScheme,
            typography = buildSamTypography(isTamil),
            shapes = SamShapes,
            content = content
        )
    }
}
