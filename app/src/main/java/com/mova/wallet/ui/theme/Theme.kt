package com.mova.wallet.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = AppGreen,
    onPrimary = OnGreen,
    primaryContainer = GreenContainer,
    onPrimaryContainer = OnGreenContainer,
    secondary = AppBlue,
    onSecondary = OnBlue,
    secondaryContainer = BlueContainer,
    onSecondaryContainer = OnBlueContainer,
    tertiary = AppYellow,
    onTertiary = OnYellow,
    tertiaryContainer = YellowContainer,
    onTertiaryContainer = OnYellowContainer,
    background = PureWhite,
    onBackground = SoftInk,
    surface = PureWhite,
    onSurface = SoftInk,
    surfaceVariant = BlueContainer,
    onSurfaceVariant = SoftGrey,
    error = ExpenseRed,
    onError = OnGreen,
)

private val DarkColorScheme = darkColorScheme(
    primary = AppGreen,
    onPrimary = OnGreen,
    primaryContainer = DarkGreenContainer,
    onPrimaryContainer = GreenContainer,
    secondary = AppBlue,
    onSecondary = OnBlue,
    secondaryContainer = DarkBlueContainer,
    onSecondaryContainer = BlueContainer,
    tertiary = AppYellow,
    onTertiary = SoftInk,
    tertiaryContainer = DarkYellowContainer,
    onTertiaryContainer = YellowContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = SoftGreyLight,
    error = ExpenseRedDark,
    onError = DarkBackground,
)

@Composable
fun MovaWalletTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
