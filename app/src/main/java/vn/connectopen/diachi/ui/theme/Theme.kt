package vn.connectopen.diachi.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import vn.connectopen.diachi.data.ThemeMode

@Immutable
data class BrandPalette(
    val isDark: Boolean,
    val bgPrimary: Color,
    val surfaceLowest: Color,
    val surfaceLow: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val surfaceStroke: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentPrimary: Color,
    val accentDeep: Color,
    val accentSky: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val navSurface: Color,
    val tonalButtonBg: Color,
    val dividerSep: Color,
    val badgeMergedBg: Color,
    val badgeMergedText: Color,
    val badgeKeptBg: Color,
    val badgeKeptText: Color,
    val badgeSplitBg: Color,
    val badgeSplitText: Color,
    val badgeUpdateBg: Color,
    val badgeUpdateText: Color
)

private val NightBrandPalette = BrandPalette(
    isDark = true,
    bgPrimary = Color(0xFF000000),
    surfaceLowest = Color(0xFF0B111B),
    surfaceLow = Color(0xFF111927),
    surface = Color(0xFF182232),
    surfaceHigh = Color(0xFF212E42),
    surfaceStroke = Color(0x26FFFFFF),
    textPrimary = Color(0xFFF5F7FA),
    textSecondary = Color(0xFF94A3B8),
    accentPrimary = Color(0xFF14B8A6),
    accentDeep = Color(0xFF0D9488),
    accentSky = Color(0xFF38BDF8),
    accentContainer = Color(0xFF0D3330),
    onAccentContainer = Color(0xFFCCFBF1),
    navSurface = Color(0xF20B111B),
    tonalButtonBg = Color(0xFF182232),
    dividerSep = Color(0x18FFFFFF),
    badgeMergedBg = Color(0x2938BDF8),
    badgeMergedText = Color(0xFF7DD3FC),
    badgeKeptBg = Color(0x2910B981),
    badgeKeptText = Color(0xFF6EE7B7),
    badgeSplitBg = Color(0x29F59E0B),
    badgeSplitText = Color(0xFFFCD34D),
    badgeUpdateBg = Color(0x29818CF8),
    badgeUpdateText = Color(0xFFA5B4FC)
)

private val DaylightBrandPalette = BrandPalette(
    isDark = false,
    bgPrimary = Color(0xFFF3F6FB),
    surfaceLowest = Color(0xFFFFFFFF),
    surfaceLow = Color(0xFFF8FAFC),
    surface = Color(0xFFEDF4F6),
    surfaceHigh = Color(0xFFDFECEF),
    surfaceStroke = Color(0x1A0F172A),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    accentPrimary = Color(0xFF0D9488),
    accentDeep = Color(0xFF0F766E),
    accentSky = Color(0xFF0284C7),
    accentContainer = Color(0xFFCCFBF1),
    onAccentContainer = Color(0xFF115E59),
    navSurface = Color(0xF7FFFFFF),
    tonalButtonBg = Color(0xFFE6EEF3),
    dividerSep = Color(0x140F172A),
    badgeMergedBg = Color(0xFFE0F2FE),
    badgeMergedText = Color(0xFF0369A1),
    badgeKeptBg = Color(0xFFD1FAE5),
    badgeKeptText = Color(0xFF047857),
    badgeSplitBg = Color(0xFFFEF3C7),
    badgeSplitText = Color(0xFFB45309),
    badgeUpdateBg = Color(0xFFE0E7FF),
    badgeUpdateText = Color(0xFF4338CA)
)

private val BrandDarkScheme = darkColorScheme(
    primary = Color(0xFF14B8A6),
    onPrimary = Color(0xFF00201C),
    primaryContainer = Color(0xFF0D3330),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF001E2E),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF5F7FA),
    surface = Color(0xFF0B111B),
    onSurface = Color(0xFFF5F7FA),
    surfaceVariant = Color(0xFF182232),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0x26FFFFFF),
    outlineVariant = Color(0x18FFFFFF)
)

private val BrandLightScheme = lightColorScheme(
    primary = Color(0xFF0D9488),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF115E59),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    background = Color(0xFFF3F6FB),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEDF4F6),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0)
)

val LocalBrandPalette = staticCompositionLocalOf { DaylightBrandPalette }

@Composable
fun DiaChiConnectTheme(
    themeMode: ThemeMode,
    dynamicColorEnabled: Boolean,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val context = LocalContext.current
    val baseScheme = if (useDark) BrandDarkScheme else BrandLightScheme
    val colorScheme = if (dynamicColorEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        baseScheme
    }

    val basePalette = if (useDark) NightBrandPalette else DaylightBrandPalette
    val palette = if (dynamicColorEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        basePalette.copy(
            accentPrimary = colorScheme.primary,
            accentDeep = colorScheme.primary,
            accentContainer = colorScheme.primaryContainer,
            onAccentContainer = colorScheme.onPrimaryContainer
        )
    } else {
        basePalette
    }

    CompositionLocalProvider(LocalBrandPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
