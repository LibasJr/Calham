package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class FinanceColors(
    val profit: Color,
    val profitContainer: Color,
    val loss: Color,
    val lossContainer: Color,
    val dividend: Color,
    val dividendContainer: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val heroAccent: Color,
    val heroGold: Color
)

private val LightFinanceColors = FinanceColors(
    profit = Color(0xFF059669),
    profitContainer = Color(0xFFD1FAE5),
    loss = CrimsonLoss,
    lossContainer = CrimsonSoftContainer,
    dividend = GoldPrimary,
    dividendContainer = GoldSoftContainer,
    heroStart = Color(0xFF0B3B2E),
    heroEnd = Color(0xFF07261E),
    heroAccent = EmeraldMint,
    heroGold = GoldBright
)

private val DarkFinanceColors = FinanceColors(
    profit = EmeraldMint,
    profitContainer = Color(0xFF10382B),
    loss = CrimsonLossLight,
    lossContainer = CrimsonDarkContainer,
    dividend = GoldBright,
    dividendContainer = GoldDarkContainer,
    heroStart = Color(0xFF0F4A3A),
    heroEnd = Color(0xFF092820),
    heroAccent = EmeraldMint,
    heroGold = GoldBright
)

val LocalFinanceColors = staticCompositionLocalOf { LightFinanceColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoftContainer,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldPrimary,
    onSecondary = Color.White,
    secondaryContainer = GoldSoftContainer,
    onSecondaryContainer = Color(0xFF451A03),
    tertiary = EmeraldDeep,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD7ECE4),
    onTertiaryContainer = EmeraldDeep,
    error = CrimsonLoss,
    onError = Color.White,
    errorContainer = CrimsonSoftContainer,
    onErrorContainer = Color(0xFF7F1D1D),
    background = IvoryBackground,
    onBackground = SlateInk,
    surface = PureSurface,
    onSurface = SlateInk,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = SlateMuted,
    outline = SlateOutline,
    outlineVariant = Color(0xFFE4ECE7),
    surfaceContainerLowest = PureSurface,
    surfaceContainerLow = Color(0xFFFAFBF9),
    surfaceContainer = Color(0xFFF0F4F1),
    surfaceContainerHigh = Color(0xFFE8EFEA),
    surfaceContainerHighest = Color(0xFFDFE8E2)
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldMint,
    onPrimary = Color(0xFF04261C),
    primaryContainer = EmeraldDarkContainer,
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = GoldBright,
    onSecondary = Color(0xFF2E1A00),
    secondaryContainer = GoldDarkContainer,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = EmeraldBright,
    onTertiary = Color(0xFF04261C),
    tertiaryContainer = Color(0xFF15382D),
    onTertiaryContainer = Color(0xFFBBF7D0),
    error = CrimsonLossLight,
    onError = Color(0xFF450A0A),
    errorContainer = CrimsonDarkContainer,
    onErrorContainer = Color(0xFFFECACA),
    background = ObsidianBackground,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = MutedMintText,
    outline = ObsidianOutline,
    outlineVariant = Color(0xFF1E2F29),
    surfaceContainerLowest = Color(0xFF070D0B),
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = Color(0xFF15221E),
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = Color(0xFF21332D)
)

val SahamShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

enum class ThemePreference {
    SYSTEM, LIGHT, DARK
}

@Composable
fun SahamCalcTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val financeColors = if (darkTheme) DarkFinanceColors else LightFinanceColors

    CompositionLocalProvider(LocalFinanceColors provides financeColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SahamTypography,
            shapes = SahamShapes,
            content = content
        )
    }
}
