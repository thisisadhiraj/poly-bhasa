package com.infogiant.polybhasapro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.infogiant.polybhasapro.data.model.AppThemeMode

@Immutable
data class PolyBhasaBrandColors(
    val mode: AppThemeMode,
    val primary: Color,
    val primaryDark: Color,
    val accent: Color,
    val softTint: Color,
    val onPrimary: Color,
    val surface: Color = Color(0xFFFFFFFF),
    val background: Color = Color(0xFFF8FAFC),
    val inkPrimary: Color = Color(0xFF0F172A),
    val inkSecondary: Color = Color(0xFF475569),
    val hairlineBorder: Color = Color(0xFFE2E8F0)
)

private val TurquoiseBrand = PolyBhasaBrandColors(
    mode = AppThemeMode.TURQUOISE,
    primary = Color(0xFF0D9488),
    primaryDark = Color(0xFF0F766E),
    accent = Color(0xFF14B8A6),
    softTint = Color(0xFFF0FDFA),
    onPrimary = Color(0xFFFFFFFF)
)

private val BlueBrand = PolyBhasaBrandColors(
    mode = AppThemeMode.BLUE,
    primary = Color(0xFF0284C7),
    primaryDark = Color(0xFF0369A1),
    accent = Color(0xFF0EA5E9),
    softTint = Color(0xFFF0F9FF),
    onPrimary = Color(0xFFFFFFFF)
)

val LocalBrandColors = staticCompositionLocalOf { TurquoiseBrand }

private val AppTypography = Typography(
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = Color(0xFF0F172A)
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = Color(0xFF0F172A)
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = Color(0xFF0F172A)
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun PolyBhasaTheme(
    themeMode: AppThemeMode,
    content: @Composable () -> Unit
) {
    val brand = when (themeMode) {
        AppThemeMode.TURQUOISE -> TurquoiseBrand
        AppThemeMode.BLUE -> BlueBrand
    }

    val colorScheme = lightColorScheme(
        primary = brand.primary,
        onPrimary = brand.onPrimary,
        primaryContainer = brand.softTint,
        onPrimaryContainer = brand.primaryDark,
        secondary = brand.accent,
        onSecondary = brand.onPrimary,
        secondaryContainer = brand.softTint,
        onSecondaryContainer = brand.primaryDark,
        background = brand.background,
        onBackground = brand.inkPrimary,
        surface = brand.surface,
        onSurface = brand.inkPrimary,
        surfaceVariant = brand.softTint,
        onSurfaceVariant = brand.inkSecondary,
        outline = brand.hairlineBorder
    )

    CompositionLocalProvider(LocalBrandColors provides brand) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
