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
data class ExtendedColors(
    val heroScrimStart: Color,
    val heroScrimMid: Color,
    val heroScrimEnd: Color,
    val heroOnBanner: Color,
    val heroOnBannerMuted: Color,
    val heroAccentGold: Color,
    val heroGlassSurface: Color,
    val priorityHigh: Color,
    val priorityHighContainer: Color,
    val priorityMedium: Color,
    val priorityMediumContainer: Color,
    val priorityLow: Color,
    val priorityLowContainer: Color
)

private val LightExtendedColors = ExtendedColors(
    heroScrimStart = HeroScrimStartLight,
    heroScrimMid = HeroScrimMidLight,
    heroScrimEnd = HeroScrimEndLight,
    heroOnBanner = HeroOnBanner,
    heroOnBannerMuted = HeroOnBannerMuted,
    heroAccentGold = HeroAccentGold,
    heroGlassSurface = HeroGlassSurface,
    priorityHigh = PriorityHighLight,
    priorityHighContainer = PriorityHighContainerLight,
    priorityMedium = PriorityMediumLight,
    priorityMediumContainer = PriorityMediumContainerLight,
    priorityLow = PriorityLowLight,
    priorityLowContainer = PriorityLowContainerLight
)

private val DarkExtendedColors = ExtendedColors(
    heroScrimStart = HeroScrimStartDark,
    heroScrimMid = HeroScrimMidDark,
    heroScrimEnd = HeroScrimEndDark,
    heroOnBanner = HeroOnBanner,
    heroOnBannerMuted = HeroOnBannerMuted,
    heroAccentGold = HeroAccentGold,
    heroGlassSurface = HeroGlassSurface,
    priorityHigh = PriorityHighDark,
    priorityHighContainer = PriorityHighContainerDark,
    priorityMedium = PriorityMediumDark,
    priorityMediumContainer = PriorityMediumContainerDark,
    priorityLow = PriorityLowDark,
    priorityLowContainer = PriorityLowContainerDark
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = OnEmeraldLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = TerracottaSecondaryLight,
    onSecondary = OnTerracottaLight,
    secondaryContainer = TerracottaContainerLight,
    onSecondaryContainer = OnTerracottaContainerLight,
    tertiary = MarigoldTertiaryLight,
    onTertiary = OnMarigoldLight,
    tertiaryContainer = MarigoldContainerLight,
    onTertiaryContainer = OnMarigoldContainerLight,
    background = IvoryBackgroundLight,
    onBackground = InkOnBackgroundLight,
    surface = IvoryBackgroundLight,
    onSurface = InkOnBackgroundLight,
    surfaceVariant = LinenSurfaceVariantLight,
    onSurfaceVariant = SlateOnSurfaceVariantLight,
    surfaceContainerLowest = SurfaceLowestLight,
    surfaceContainerLow = SurfaceLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceHighLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = TerracottaSecondaryDark,
    onSecondary = OnTerracottaDark,
    secondaryContainer = TerracottaContainerDark,
    onSecondaryContainer = OnTerracottaContainerDark,
    tertiary = MarigoldTertiaryDark,
    onTertiary = OnMarigoldDark,
    tertiaryContainer = MarigoldContainerDark,
    onTertiaryContainer = OnMarigoldContainerDark,
    background = NightBackgroundDark,
    onBackground = IvoryOnBackgroundDark,
    surface = NightBackgroundDark,
    onSurface = IvoryOnBackgroundDark,
    surfaceVariant = MossSurfaceVariantDark,
    onSurfaceVariant = MistOnSurfaceVariantDark,
    surfaceContainerLowest = SurfaceLowestDark,
    surfaceContainerLow = SurfaceLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceHighDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

val AmarKajShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object AmarKajThemeTokens {
    val extendedColors: ExtendedColors
        @Composable
        get() = LocalExtendedColors.current
}

@Composable
fun AmarKajTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AmarKajTypography,
            shapes = AmarKajShapes,
            content = content
        )
    }
}
