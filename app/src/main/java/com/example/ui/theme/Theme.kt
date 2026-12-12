package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RsDarkColorScheme = darkColorScheme(
    primary = NeonBlue,
    onPrimary = PureBlack,
    primaryContainer = DeepBlueGlow,
    onPrimaryContainer = CyberCyan,
    secondary = ElectricAzure,
    onSecondary = PureBlack,
    secondaryContainer = MidnightBlueContainer,
    onSecondaryContainer = CyberCyan,
    tertiary = CyberCyan,
    onTertiary = PureBlack,
    background = PureBlack,
    onBackground = CrispWhite,
    surface = ObsidianVoid,
    onSurface = CrispWhite,
    surfaceVariant = CarbonCard,
    onSurfaceVariant = CoolSlate,
    surfaceContainerLowest = PureBlack,
    surfaceContainerLow = ObsidianVoid,
    surfaceContainer = DeepSlateSurface,
    surfaceContainerHigh = CarbonCard,
    surfaceContainerHighest = ElevatedCarbon,
    outline = NeonOutline,
    outlineVariant = SubtleDivider,
    error = ErrorCrimson,
    onError = PureBlack,
    errorContainer = ErrorContainerDark,
    onErrorContainer = CrispWhite
)

val RsShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun RsEditorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RsDarkColorScheme,
        typography = Typography,
        shapes = RsShapes,
        content = content
    )
}
