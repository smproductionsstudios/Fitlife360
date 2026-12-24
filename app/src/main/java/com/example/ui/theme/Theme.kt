package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorBorderSafe = androidx.compose.ui.graphics.Color(0xFF232E25)
private val ColorOutlineSoft = androidx.compose.ui.graphics.Color(0xFF1D261F)

private val FitLifeDarkColorScheme = darkColorScheme(
    primary = ElectricGreen,
    onPrimary = OnElectricGreen,
    primaryContainer = ElectricGreenContainer,
    onPrimaryContainer = ElectricGreenBright,
    secondary = PureWhite,
    onSecondary = ObsidianBlack,
    secondaryContainer = CharcoalElevated,
    onSecondaryContainer = PureWhite,
    tertiary = CyanHydration,
    onTertiary = ObsidianBlack,
    tertiaryContainer = CyanContainer,
    onTertiaryContainer = PureWhite,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = CarbonSurface,
    onSurface = PureWhite,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = MistSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = CarbonSurface,
    surfaceContainer = CharcoalElevated,
    surfaceContainerHigh = GraphiteHigh,
    surfaceContainerHighest = ColorBorderSafe,
    outline = HairlineBorder,
    outlineVariant = ColorOutlineSoft,
    error = CrimsonError,
    onError = ObsidianBlack,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonError
)

val FitLifeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FitLifeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FitLifeDarkColorScheme,
        typography = Typography,
        shapes = FitLifeShapes,
        content = content
    )
}
