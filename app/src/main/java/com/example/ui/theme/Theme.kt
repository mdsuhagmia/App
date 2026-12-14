package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val JamalpurLightColorScheme = lightColorScheme(
    primary = CrimsonRed,
    onPrimary = PureWhite,
    primaryContainer = CrimsonTint,
    onPrimaryContainer = CrimsonRedDark,
    secondary = EditorialNavy,
    onSecondary = PureWhite,
    secondaryContainer = NavyTint,
    onSecondaryContainer = EditorialNavy,
    tertiary = EditorialNavyLight,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = PaperSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = PaperSurface,
    surfaceContainer = SoftSlate,
    outline = BorderSlate,
    outlineVariant = BorderSlate,
    error = CrimsonRedDark,
    onError = PureWhite
)

private val JamalpurShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun JamalpurNewsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JamalpurLightColorScheme,
        typography = JamalpurTypography,
        shapes = JamalpurShapes,
        content = content
    )
}
