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
    val mintAccent: Color,
    val mintContainer: Color,
    val onMintContainer: Color,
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

/**
 * Option 3 (Tối Giản Tương Phản — OLED Midnight Bento)
 * Pure Black #000000 + Carbon Cards #121318 + Cobalt #3B82F6 + Neon Mint #34D399
 */
private val NightBrandPalette = BrandPalette(
    isDark = true,
    bgPrimary = Color(0xFF000000),
    surfaceLowest = Color(0xFF101218),
    surfaceLow = Color(0xFF171A23),
    surface = Color(0xFF16213A),
    surfaceHigh = Color(0xFF1E2D52),
    surfaceStroke = Color(0xFF252A36),
    textPrimary = Color(0xFFFAFAFA),
    textSecondary = Color(0xFF9CA3AF),
    accentPrimary = Color(0xFF3B82F6),
    accentDeep = Color(0xFF2563EB),
    accentSky = Color(0xFF60A5FA),
    accentContainer = Color(0xFF172554),
    onAccentContainer = Color(0xFFBFDBFE),
    mintAccent = Color(0xFF34D399),
    mintContainer = Color(0xFF064E3B),
    onMintContainer = Color(0xFF6EE7B7),
    navSurface = Color(0xFF050608),
    tonalButtonBg = Color(0xFF1A1E29),
    dividerSep = Color(0xFF222631),
    badgeMergedBg = Color(0xFF172554),
    badgeMergedText = Color(0xFF93C5FD),
    badgeKeptBg = Color(0xFF064E3B),
    badgeKeptText = Color(0xFF6EE7B7),
    badgeSplitBg = Color(0xFF451A03),
    badgeSplitText = Color(0xFFFCD34D),
    badgeUpdateBg = Color(0xFF2E1065),
    badgeUpdateText = Color(0xFFC4B5FD)
)

/**
 * Option 3 (Tối Giản Tương Phản — Pure Light Bento)
 * Pure White #FFFFFF + Ice Grey #F4F6FA + Cobalt Tint #ECF3FF + Cobalt #2563EB + Mint #16A34A
 */
private val DaylightBrandPalette = BrandPalette(
    isDark = false,
    bgPrimary = Color(0xFFFFFFFF),
    surfaceLowest = Color(0xFFFFFFFF),
    surfaceLow = Color(0xFFF4F6FA),
    surface = Color(0xFFECF3FF),
    surfaceHigh = Color(0xFFDBEAFE),
    surfaceStroke = Color(0xFFE2E8F0),
    textPrimary = Color(0xFF09090B),
    textSecondary = Color(0xFF525866),
    accentPrimary = Color(0xFF2563EB),
    accentDeep = Color(0xFF1D4ED8),
    accentSky = Color(0xFF3B82F6),
    accentContainer = Color(0xFFDBEAFE),
    onAccentContainer = Color(0xFF1D4ED8),
    mintAccent = Color(0xFF16A34A),
    mintContainer = Color(0xFFDCFCE7),
    onMintContainer = Color(0xFF15803D),
    navSurface = Color(0xFFFFFFFF),
    tonalButtonBg = Color(0xFFF1F5F9),
    dividerSep = Color(0xFFE2E8F0),
    badgeMergedBg = Color(0xFFDBEAFE),
    badgeMergedText = Color(0xFF1D4ED8),
    badgeKeptBg = Color(0xFFDCFCE7),
    badgeKeptText = Color(0xFF15803D),
    badgeSplitBg = Color(0xFFFEF3C7),
    badgeSplitText = Color(0xFFB45309),
    badgeUpdateBg = Color(0xFFEDE9FE),
    badgeUpdateText = Color(0xFF6D28D9)
)

private val BrandDarkScheme = darkColorScheme(
    primary = Color(0xFF3B82F6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF172554),
    onPrimaryContainer = Color(0xFFBFDBFE),
    secondary = Color(0xFF34D399),
    onSecondary = Color(0xFF022C22),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFAFAFA),
    surface = Color(0xFF101218),
    onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF171A23),
    onSurfaceVariant = Color(0xFF9CA3AF),
    outline = Color(0xFF252A36),
    outlineVariant = Color(0xFF222631)
)

private val BrandLightScheme = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1D4ED8),
    secondary = Color(0xFF16A34A),
    onSecondary = Color.White,
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF09090B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF09090B),
    surfaceVariant = Color(0xFFF4F6FA),
    onSurfaceVariant = Color(0xFF525866),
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
