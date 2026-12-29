package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.isPersian

private val LightColorScheme = lightColorScheme(
    primary = OasisGreen,
    onPrimary = Color.White,
    primaryContainer = SproutSage,
    onPrimaryContainer = DeepCypress,
    secondary = Terracotta,
    onSecondary = Color.White,
    secondaryContainer = WarmAdobe,
    onSecondaryContainer = BurntClay,
    tertiary = SaffronOchre,
    onTertiary = Color.White,
    tertiaryContainer = SunlitStraw,
    onTertiaryContainer = Color(0xFF3E2600),
    background = ParchmentBg,
    onBackground = InkDark,
    surface = LimestoneSurface,
    onSurface = InkDark,
    surfaceVariant = SandContainer,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = SandContainerLow,
    surfaceContainer = SandContainer,
    surfaceContainerHigh = SandContainerHigh,
    outline = OutlineStone,
    outlineVariant = OutlineStoneSubtle,
)

private val DarkColorScheme = darkColorScheme(
    primary = OasisGreenDark,
    onPrimary = DeepCypress,
    primaryContainer = SproutSageDark,
    onPrimaryContainer = SproutSage,
    secondary = TerracottaDark,
    onSecondary = BurntClay,
    secondaryContainer = WarmAdobeDark,
    onSecondaryContainer = WarmAdobe,
    tertiary = SaffronOchreDark,
    onTertiary = Color(0xFF3E2600),
    tertiaryContainer = SunlitStrawDark,
    onTertiaryContainer = SunlitStraw,
    background = DarkSoilBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkContainer,
    onSurfaceVariant = DarkInkMuted,
    surfaceContainerLowest = Color(0xFF0F0D0B),
    surfaceContainerLow = DarkContainerLow,
    surfaceContainer = DarkContainer,
    surfaceContainerHigh = DarkContainerHigh,
    outline = DarkOutline,
    outlineVariant = Color(0xFF38322B),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun Harvest50Theme(
    language: AppLanguage = AppLanguage.EN,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val isFa = language.isPersian()
    val layoutDirection = if (isFa) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(isFa),
            shapes = AppShapes,
            content = content
        )
    }
}
