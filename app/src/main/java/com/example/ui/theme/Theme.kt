package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ObservatoryDarkColorScheme = darkColorScheme(
    primary = CelestialGold,
    onPrimary = ObsidianNight,
    primaryContainer = CelestialGoldContainer,
    onPrimaryContainer = CelestialGold,
    secondary = TealEmpirical,
    onSecondary = ObsidianNight,
    secondaryContainer = TealEmpiricalContainer,
    onSecondaryContainer = TealEmpirical,
    tertiary = VioletSynthesis,
    onTertiary = ObsidianNight,
    tertiaryContainer = VioletSynthesisContainer,
    onTertiaryContainer = VioletSynthesis,
    background = ObsidianNight,
    onBackground = StarlightWhite,
    surface = SlateObservatory,
    onSurface = StarlightWhite,
    surfaceVariant = IndigoSurface,
    onSurfaceVariant = MistGray,
    surfaceContainerLow = SlateObservatory,
    surfaceContainer = IndigoSurface,
    surfaceContainerHigh = IndigoSurfaceHigh,
    outline = HairlineSlate,
    outlineVariant = IndigoSurfaceHigh,
    error = RoseAlert,
    onError = ObsidianNight,
)

val PerspectiveShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)

@Composable
fun PerspectiveTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ObservatoryDarkColorScheme,
        typography = AppTypography,
        shapes = PerspectiveShapes,
        content = content,
    )
}
