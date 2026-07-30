package com.mova.wallet.ui.theme

import androidx.compose.material3.MaterialTheme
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

@Composable
fun MovaWalletTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
