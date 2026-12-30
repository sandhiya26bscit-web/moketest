package com.translia.dictionary.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = CreamOnPrimary,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = DarkBrownOnPrimaryContainer,
    secondary = GoldenYellowSecondary,
    onSecondary = DarkBrownOnSecondary,
    secondaryContainer = HoneyCreamContainer,
    onSecondaryContainer = WalnutOnSecondaryContainer,
    tertiary = SageGreenTertiary,
    onTertiary = CreamOnTertiary,
    tertiaryContainer = SageMistContainer,
    onTertiaryContainer = DeepMossOnTertiaryContainer,
    background = CreamBackground,
    onBackground = DarkBrownOnBackground,
    surface = IvoryCreamSurface,
    onSurface = DarkBrownOnBackground,
    surfaceVariant = OatmealSurfaceVariant,
    onSurfaceVariant = CocoaOnSurfaceVariant,
    outline = WarmTaupeOutline,
    outlineVariant = LinenOutlineVariant,
    error = ErrorClayLight
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkTerracottaPrimary,
    onPrimary = DarkTerracottaOnPrimary,
    primaryContainer = DarkTerracottaContainer,
    onPrimaryContainer = DarkCreamOnPrimaryContainer,
    secondary = DarkGoldenSecondary,
    onSecondary = DarkGoldenOnSecondary,
    secondaryContainer = DarkGoldenContainer,
    onSecondaryContainer = DarkHoneyOnSecondaryContainer,
    tertiary = DarkSageTertiary,
    onTertiary = DarkSageOnTertiary,
    tertiaryContainer = DarkSageContainer,
    onTertiaryContainer = DarkSageOnTertiaryContainer,
    background = DarkBrownBackground,
    onBackground = CreamOnDarkBackground,
    surface = EspressoSurface,
    onSurface = CreamOnDarkBackground,
    surfaceVariant = MochaSurfaceVariant,
    onSurfaceVariant = AlmondOnSurfaceVariant,
    outline = CinnamonOutline,
    outlineVariant = DeepUmberOutlineVariant,
    error = ErrorClayDark
)

@Composable
fun TransliaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScaleMultiplier: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = (currentDensity.fontScale * fontScaleMultiplier).coerceIn(0.8f, 1.8f)
    )

    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TransliaTypography,
            content = content
        )
    }
}
