package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PixelDungeonColorScheme = darkColorScheme(
    primary = TorchAmber,
    onPrimary = DungeonObsidian,
    primaryContainer = TorchAmberDeep,
    onPrimaryContainer = TorchAmberBright,
    secondary = ArcaneBlue,
    onSecondary = DungeonObsidian,
    secondaryContainer = DungeonPanelElevated,
    onSecondaryContainer = ParchmentText,
    tertiary = PositiveGreen,
    onTertiary = DungeonObsidian,
    background = DungeonObsidian,
    onBackground = ParchmentText,
    surface = DungeonSlate,
    onSurface = ParchmentText,
    surfaceVariant = DungeonPanel,
    onSurfaceVariant = MutedStoneText,
    surfaceContainerLowest = DungeonVoid,
    surfaceContainerLow = DungeonObsidian,
    surfaceContainer = DungeonSlate,
    surfaceContainerHigh = DungeonPanel,
    surfaceContainerHighest = DungeonPanelElevated,
    outline = DungeonBorder,
    outlineVariant = DungeonPanelElevated,
    error = NegativeRed,
    onError = DungeonObsidian
)

private val PixelDungeonShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(6.dp),
    extraLarge = RoundedCornerShape(8.dp)
)

@Composable
fun PixelDungeonTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PixelDungeonColorScheme,
        typography = Typography,
        shapes = PixelDungeonShapes,
        content = content
    )
}
