package com.example.ui.theme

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
data class MotoCekExtras(
    val isDark: Boolean,
    val cardBorder: Color,
    val headerBg: Color,
    val safeBg: Color,
    val safeContent: Color,
    val warningBg: Color,
    val warningContent: Color,
    val criticalBg: Color,
    val criticalContent: Color,
    val infoBg: Color,
    val infoContent: Color,
    val coolingBg: Color,
    val coolingContent: Color,
    val subtleSurface: Color
)

private val LightExtras = MotoCekExtras(
    isDark = false,
    cardBorder = LightBorder,
    headerBg = HondaRed,
    safeBg = StatusSafeBgLight,
    safeContent = StatusSafe,
    warningBg = StatusWarningBgLight,
    warningContent = Color(0xFF92400E),
    criticalBg = StatusCriticalBgLight,
    criticalContent = Color(0xFFB91C1C),
    infoBg = StatusInfoBgLight,
    infoContent = Color(0xFF1D4ED8),
    coolingBg = CoolingCyanBgLight,
    coolingContent = CoolingCyan,
    subtleSurface = LightSurfaceVariant
)

private val DarkExtras = MotoCekExtras(
    isDark = true,
    cardBorder = DarkBorder,
    headerBg = HondaRedDark,
    safeBg = StatusSafeBgDark.copy(alpha = 0.55f),
    safeContent = StatusSafeTextDark,
    warningBg = StatusWarningBgDark.copy(alpha = 0.65f),
    warningContent = StatusWarningTextDark,
    criticalBg = StatusCriticalBgDark.copy(alpha = 0.65f),
    criticalContent = StatusCriticalTextDark,
    infoBg = StatusInfoBgDark.copy(alpha = 0.45f),
    infoContent = StatusInfoTextDark,
    coolingBg = CoolingCyanBgDark.copy(alpha = 0.55f),
    coolingContent = CoolingCyanTextDark,
    subtleSurface = DarkSurfaceElevated
)

val LocalMotoCekExtras = staticCompositionLocalOf { LightExtras }

private val DarkColorScheme = darkColorScheme(
    primary = HondaRedAccent,
    onPrimary = Color.White,
    primaryContainer = HondaRedSoftDark,
    onPrimaryContainer = Color(0xFFFCA5A5),
    secondary = StatusWarningBright,
    onSecondary = Color(0xFF451A03),
    secondaryContainer = StatusWarningBgDark,
    onSecondaryContainer = StatusWarningTextDark,
    tertiary = StatusInfo,
    onTertiary = Color.White,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorder.copy(alpha = 0.6f),
    error = StatusCritical,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = HondaRed,
    onPrimary = Color.White,
    primaryContainer = HondaRedSoft,
    onPrimaryContainer = HondaRedDark,
    secondary = StatusWarningBright,
    onSecondary = Color(0xFF451A03),
    secondaryContainer = StatusWarningBgLight,
    onSecondaryContainer = Color(0xFF92400E),
    tertiary = StatusInfo,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightBorder.copy(alpha = 0.7f),
    error = StatusCritical,
    onError = Color.White
)

val MotoCekShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun MotoCekHondaTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extras = if (darkTheme) DarkExtras else LightExtras

    CompositionLocalProvider(LocalMotoCekExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = MotoCekShapes,
            content = content
        )
    }
}
