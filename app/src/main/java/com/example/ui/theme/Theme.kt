package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MindHunterDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = MidnightAbyss,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = ParchmentSilver,
    secondary = InvestigationAmber,
    onSecondary = MidnightAbyss,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberBright,
    tertiary = VerifiedEmerald,
    onTertiary = MidnightAbyss,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = ParchmentSilver,
    error = ContradictionCrimson,
    onError = ParchmentSilver,
    errorContainer = CrimsonContainer,
    onErrorContainer = ParchmentSilver,
    background = MidnightAbyss,
    onBackground = ParchmentSilver,
    surface = DeepNavy,
    onSurface = ParchmentSilver,
    surfaceVariant = SlateTactical,
    onSurfaceVariant = MetallicSteel,
    surfaceContainerLowest = MidnightAbyss,
    surfaceContainerLow = DeepNavy,
    surfaceContainer = NavyPanel,
    surfaceContainerHigh = SlateTactical,
    surfaceContainerHighest = SlateElevated,
    outline = HairlineSteel,
    outlineVariant = SlateTactical,
)

private val MindHunterShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun MindHunterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MindHunterDarkColorScheme,
        typography = MindHunterTypography,
        shapes = MindHunterShapes,
        content = content,
    )
}
