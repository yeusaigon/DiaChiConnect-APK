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
    val heroSkyStart: Color,
    val heroSkyEnd: Color,
    val surfaceLowest: Color,
    val surfaceLow: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val surfaceStroke: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentPrimary: Color,
    val onCtaInk: Color,
    val accentDeep: Color,
    val accentSky: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val cyanPrimary: Color,
    val onCyanInk: Color,
    val cyanContainer: Color,
    val onCyanContainer: Color,
    val swapRingBg: Color,
    val swapRingBorder: Color,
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
 * Option A (Sắc Xanh Công Dân Trẻ — OLED Aurora Dark)
 * Deep Cyan Midnight #050E17 + Card #0D2131 + Bright Tangerine #FF7A1A + Luminous Cyan #22D3EE
 */
private val NightBrandPalette = BrandPalette(
    isDark = true,
    bgPrimary = Color(0xFF050E17),
    heroSkyStart = Color(0xFF082B40),
    heroSkyEnd = Color(0xFF050E17),
    surfaceLowest = Color(0xFF091825),
    surfaceLow = Color(0xFF0D2131),
    surface = Color(0xFF102B3F),
    surfaceHigh = Color(0xFF153A54),
    surfaceStroke = Color(0xFF1B4965),
    textPrimary = Color(0xFFF0FDFF),
    textSecondary = Color(0xFF9AD6E8),
    accentPrimary = Color(0xFFFF7A1A),
    onCtaInk = Color(0xFF1F0C00),
    accentDeep = Color(0xFFEA580C),
    accentSky = Color(0xFF22D3EE),
    accentContainer = Color(0xFF3B1806),
    onAccentContainer = Color(0xFFFED7AA),
    cyanPrimary = Color(0xFF22D3EE),
    onCyanInk = Color(0xFF05202E),
    cyanContainer = Color(0xFF123147),
    onCyanContainer = Color(0xFF67E8F9),
    swapRingBg = Color(0xFFFF6B00),
    swapRingBorder = Color(0xFF22D3EE),
    mintAccent = Color(0xFF34D399),
    mintContainer = Color(0xFF0C463B),
    onMintContainer = Color(0xFF6EE7B7),
    navSurface = Color(0xFF0E2436),
    tonalButtonBg = Color(0xFF122C42),
    dividerSep = Color(0xFF183852),
    badgeMergedBg = Color(0xFF57111F),
    badgeMergedText = Color(0xFFFDA4AF),
    badgeKeptBg = Color(0xFF0C463B),
    badgeKeptText = Color(0xFF6EE7B7),
    badgeSplitBg = Color(0xFF451A03),
    badgeSplitText = Color(0xFFFCD34D),
    badgeUpdateBg = Color(0xFF2E1065),
    badgeUpdateText = Color(0xFFC4B5FD)
)

/**
 * Option A (Sắc Xanh Công Dân Trẻ — Luminous Aqua Sky & Tangerine Pop)
 * Aqua Mist #F4FCFF + Sky Tint #A3F0FF + White Bento + Tangerine #D9480F + Cyan #0891B2
 */
private val DaylightBrandPalette = BrandPalette(
    isDark = false,
    bgPrimary = Color(0xFFF4FCFF),
    heroSkyStart = Color(0xFFA3F0FF),
    heroSkyEnd = Color(0xFFF4FCFF),
    surfaceLowest = Color(0xFFFFFFFF),
    surfaceLow = Color(0xFFFFFFFF),
    surface = Color(0xFFECFBFF),
    surfaceHigh = Color(0xFFD8F5FF),
    surfaceStroke = Color(0xFFBAE6FD),
    textPrimary = Color(0xFF072A3E),
    textSecondary = Color(0xFF365F73),
    accentPrimary = Color(0xFFD9480F),
    onCtaInk = Color(0xFFFFFFFF),
    accentDeep = Color(0xFFC2410C),
    accentSky = Color(0xFF0891B2),
    accentContainer = Color(0xFFFFEDD5),
    onAccentContainer = Color(0xFF9A3412),
    cyanPrimary = Color(0xFF0891B2),
    onCyanInk = Color.White,
    cyanContainer = Color(0xFFE0F7FF),
    onCyanContainer = Color(0xFF0E7490),
    swapRingBg = Color(0xFFFF6B00),
    swapRingBorder = Color(0xFF22D3EE),
    mintAccent = Color(0xFF047857),
    mintContainer = Color(0xFFDCFCE7),
    onMintContainer = Color(0xFF047857),
    navSurface = Color(0xFFFFFFFF),
    tonalButtonBg = Color(0xFFE8F7FD),
    dividerSep = Color(0xFFD5EFFA),
    badgeMergedBg = Color(0xFFFFE4E8),
    badgeMergedText = Color(0xFFBE123C),
    badgeKeptBg = Color(0xFFDCFCE7),
    badgeKeptText = Color(0xFF047857),
    badgeSplitBg = Color(0xFFFEF3C7),
    badgeSplitText = Color(0xFFB45309),
    badgeUpdateBg = Color(0xFFEDE9FE),
    badgeUpdateText = Color(0xFF6D28D9)
)

private val BrandDarkScheme = darkColorScheme(
    primary = Color(0xFFFF7A1A),
    onPrimary = Color(0xFF1F0C00),
    primaryContainer = Color(0xFF3B1806),
    onPrimaryContainer = Color(0xFFFED7AA),
    secondary = Color(0xFF22D3EE),
    onSecondary = Color(0xFF05202E),
    background = Color(0xFF050E17),
    onBackground = Color(0xFFF0FDFF),
    surface = Color(0xFF0D2131),
    onSurface = Color(0xFFF0FDFF),
    surfaceVariant = Color(0xFF102B3F),
    onSurfaceVariant = Color(0xFF9AD6E8),
    outline = Color(0xFF1B4965),
    outlineVariant = Color(0xFF183852)
)

private val BrandLightScheme = lightColorScheme(
    primary = Color(0xFFD9480F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFEDD5),
    onPrimaryContainer = Color(0xFF9A3412),
    secondary = Color(0xFF0891B2),
    onSecondary = Color.White,
    background = Color(0xFFF4FCFF),
    onBackground = Color(0xFF072A3E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF072A3E),
    surfaceVariant = Color(0xFFE8F7FD),
    onSurfaceVariant = Color(0xFF365F73),
    outline = Color(0xFFBAE6FD),
    outlineVariant = Color(0xFFD5EFFA)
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
            onCtaInk = colorScheme.onPrimary,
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
