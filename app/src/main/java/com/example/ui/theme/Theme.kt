package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PrimeCutsDarkColorScheme = darkColorScheme(
    primary = LuxuryGold,
    onPrimary = ObsidianBlack,
    primaryContainer = LuxuryGoldSoft,
    onPrimaryContainer = LuxuryGold,
    secondary = LuxuryAmber,
    onSecondary = ObsidianBlack,
    secondaryContainer = CharcoalElevated,
    onSecondaryContainer = PureWhite,
    tertiary = EmeraldPaid,
    onTertiary = ObsidianBlack,
    background = CharcoalBackground,
    onBackground = PureWhite,
    surface = CharcoalCard,
    onSurface = PureWhite,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = NeutralLightGray,
    outline = CharcoalBorder,
    error = CrimsonAlert,
    onError = PureWhite
)

private val PrimeCutsShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PrimeCutsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PrimeCutsDarkColorScheme,
        typography = PrimeCutsTypography,
        shapes = PrimeCutsShapes,
        content = content
    )
}
