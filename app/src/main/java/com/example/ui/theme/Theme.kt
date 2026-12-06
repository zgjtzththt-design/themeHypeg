package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PixelLightColorScheme = lightColorScheme(
    primary = PixelCyan,
    onPrimary = PixelSurfaceCard,
    primaryContainer = PixelCyanLight,
    onPrimaryContainer = PixelInk,
    secondary = PixelCoral,
    onSecondary = PixelSurfaceCard,
    secondaryContainer = PixelCoralLight,
    onSecondaryContainer = PixelInk,
    tertiary = PixelYellow,
    onTertiary = PixelInk,
    tertiaryContainer = PixelYellowLight,
    onTertiaryContainer = PixelInk,
    background = PixelSkyBg,
    onBackground = PixelInk,
    surface = PixelSurfaceCard,
    onSurface = PixelInk,
    surfaceVariant = PixelSurfaceTint,
    onSurfaceVariant = PixelMutedText,
    outline = PixelInk,
    outlineVariant = ColorTokens.SubtleOutline
)

private object ColorTokens {
    val SubtleOutline = androidx.compose.ui.graphics.Color(0xFFBBD3DC)
}

val PixelShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp)
)

@Composable
fun PixelBeatTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PixelLightColorScheme,
        typography = AppTypography,
        shapes = PixelShapes,
        content = content
    )
}
