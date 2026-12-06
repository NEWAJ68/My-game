package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HappyColorScheme = lightColorScheme(
    primary = BerryPink,
    onPrimary = CloudWhite,
    primaryContainer = LionSoftBg,
    onPrimaryContainer = DeepPlumInk,
    secondary = PandaPrimary,
    onSecondary = CloudWhite,
    secondaryContainer = PandaSoftBg,
    onSecondaryContainer = DeepPlumInk,
    tertiary = GrapePurple,
    onTertiary = CloudWhite,
    tertiaryContainer = CellEmptyBg,
    onTertiaryContainer = DeepPlumInk,
    background = SoftCreamSurface,
    onBackground = DeepPlumInk,
    surface = CloudWhite,
    onSurface = DeepPlumInk,
    surfaceVariant = CellEmptyBg,
    onSurfaceVariant = MutedPlumInk,
    outline = SoftOutline
)

val HappyShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun HappyTicTacToeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HappyColorScheme,
        typography = HappyTypography,
        shapes = HappyShapes,
        content = content
    )
}
