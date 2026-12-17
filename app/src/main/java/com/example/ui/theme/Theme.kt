package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val JagerDarkColorScheme = darkColorScheme(
    primary = IceCyan,
    onPrimary = NightDeep,
    primaryContainer = IceCyanContainer,
    onPrimaryContainer = IceCyanLight,
    secondary = ChampagneGold,
    onSecondary = NightDeep,
    secondaryContainer = ChampagneGoldContainer,
    onSecondaryContainer = ChampagneGold,
    tertiary = EvergreenMint,
    onTertiary = NightDeep,
    background = NightDeep,
    onBackground = SnowWhite,
    surface = NightCard,
    onSurface = SnowWhite,
    surfaceVariant = NightCardElevated,
    onSurfaceVariant = SlateTextMuted,
    outline = NightBorder,
)

@Composable
fun JagerWidgetTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = JagerDarkColorScheme,
        typography = Typography,
        content = content,
    )
}
