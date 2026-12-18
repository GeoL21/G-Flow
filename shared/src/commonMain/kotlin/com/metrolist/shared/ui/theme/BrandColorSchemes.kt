/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */
package com.metrolist.shared.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Brand palettes are explicit, fixed schemes. They never go through materialkolor: the tonal
// generator would desaturate them into generic pastel palettes and lose the brand identity.

private val ElegantGoldDark =
    darkColorScheme(
        primary = Color(0xFFE8C882),
        onPrimary = Color(0xFF090A0D),
        primaryContainer = Color(0xFF2D2414),
        onPrimaryContainer = Color(0xFFFFE9B3),
        secondary = Color(0xFFC9A452),
        onSecondary = Color(0xFF090A0D),
        secondaryContainer = Color(0xFF221C10),
        onSecondaryContainer = Color(0xFFF3E2B8),
        tertiary = Color(0xFFD4AF37),
        onTertiary = Color(0xFF090A0D),
        background = Color(0xFF090A0D),
        onBackground = Color(0xFFF7F2E8),
        surface = Color(0xFF121318),
        onSurface = Color(0xFFF7F2E8),
        surfaceVariant = Color(0xFF1E2028),
        onSurfaceVariant = Color(0xFFC8C2B6),
        surfaceContainerLowest = Color(0xFF050608),
        surfaceContainerLow = Color(0xFF0D0E12),
        surfaceContainer = Color(0xFF14151B),
        surfaceContainerHigh = Color(0xFF1C1E26),
        surfaceContainerHighest = Color(0xFF252833),
        outline = Color(0xFF474239),
        outlineVariant = Color(0xFF26241F),
        error = Color(0xFFCF6679),
        onError = Color(0xFF090A0D),
        inverseSurface = Color(0xFFF7F2E8),
        inverseOnSurface = Color(0xFF090A0D),
        inversePrimary = Color(0xFFB59347),
        scrim = Color(0xFF000000),
    )

private val ElegantGoldLight =
    lightColorScheme(
        primary = Color(0xFFB59347),
        onPrimary = Color(0xFF090A0D),
        primaryContainer = Color(0xFFF5E6C4),
        onPrimaryContainer = Color(0xFF2D220A),
        secondary = Color(0xFFD4AF37),
        onSecondary = Color(0xFF090A0D),
        secondaryContainer = Color(0xFFF8EED5),
        onSecondaryContainer = Color(0xFF2A210C),
        tertiary = Color(0xFF8C6D23),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFFAF6EE),
        onBackground = Color(0xFF141311),
        surface = Color(0xFFFFFDF8),
        onSurface = Color(0xFF141311),
        surfaceVariant = Color(0xFFEDE6D6),
        onSurfaceVariant = Color(0xFF4E4739),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF6F1E5),
        surfaceContainer = Color(0xFFEFE8D8),
        surfaceContainerHigh = Color(0xFFE6DEC9),
        surfaceContainerHighest = Color(0xFFDCD3BC),
        outline = Color(0xFFB5AB95),
        outlineVariant = Color(0xFFE2DAC8),
        error = Color(0xFFB00020),
        onError = Color(0xFFFFFFFF),
        inverseSurface = Color(0xFF141311),
        inverseOnSurface = Color(0xFFFAF6EE),
        inversePrimary = Color(0xFFE8C882),
        scrim = Color(0xFF000000),
    )

private val SpotifyDark =
    darkColorScheme(
        primary = Color(0xFF1DB954),
        onPrimary = Color(0xFF000000),
        primaryContainer = Color(0xFF0B3D1F),
        onPrimaryContainer = Color(0xFFB7F0C8),
        secondary = Color(0xFF1ED760),
        onSecondary = Color(0xFF000000),
        secondaryContainer = Color(0xFF0F2E1B),
        onSecondaryContainer = Color(0xFFA7F3C7),
        tertiary = Color(0xFFB3B3B3),
        onTertiary = Color(0xFF000000),
        background = Color(0xFF121212),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF121212),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF282828),
        onSurfaceVariant = Color(0xFFB3B3B3),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF121212),
        surfaceContainer = Color(0xFF1A1A1A),
        surfaceContainerHigh = Color(0xFF282828),
        surfaceContainerHighest = Color(0xFF2A2A2A),
        outline = Color(0xFF535353),
        outlineVariant = Color(0xFF282828),
        error = Color(0xFFE91429),
        onError = Color(0xFFFFFFFF),
        inverseSurface = Color(0xFFFFFFFF),
        inverseOnSurface = Color(0xFF121212),
        inversePrimary = Color(0xFF1DB954),
        scrim = Color(0xFF000000),
    )

private val DeezerDark =
    darkColorScheme(
        primary = Color(0xFFA238FF),
        onPrimary = Color(0xFF000000),
        primaryContainer = Color(0xFF3D1470),
        onPrimaryContainer = Color(0xFFE3C8FF),
        secondary = Color(0xFFFF0092),
        onSecondary = Color(0xFF000000),
        secondaryContainer = Color(0xFF5C0A3D),
        onSecondaryContainer = Color(0xFFFFC2E2),
        tertiary = Color(0xFFD01CC8),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFF0F0D13),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF0F0D13),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF1E1A26),
        onSurfaceVariant = Color(0xFFA29CB0),
        surfaceContainerLowest = Color(0xFF0A080D),
        surfaceContainerLow = Color(0xFF0F0D13),
        surfaceContainer = Color(0xFF17121F),
        surfaceContainerHigh = Color(0xFF221A30),
        surfaceContainerHighest = Color(0xFF2E2340),
        outline = Color(0xFF3D3547),
        outlineVariant = Color(0xFF241E2E),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        inverseSurface = Color(0xFFFFFFFF),
        inverseOnSurface = Color(0xFF0F0D13),
        inversePrimary = Color(0xFFA238FF),
        scrim = Color(0xFF000000),
    )

private val TidalDark =
    darkColorScheme(
        primary = Color(0xFF00FFFF),
        onPrimary = Color(0xFF000000),
        primaryContainer = Color(0xFF003738),
        onPrimaryContainer = Color(0xFFB8FFFF),
        secondary = Color(0xFFFFFFFF),
        onSecondary = Color(0xFF000000),
        secondaryContainer = Color(0xFF232323),
        onSecondaryContainer = Color(0xFFFFFFFF),
        tertiary = Color(0xFF5FD4F4),
        onTertiary = Color(0xFF000000),
        background = Color(0xFF000000),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF000000),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF181818),
        onSurfaceVariant = Color(0xFFB3B3B3),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF0A0A0A),
        surfaceContainer = Color(0xFF121212),
        surfaceContainerHigh = Color(0xFF181818),
        surfaceContainerHighest = Color(0xFF232323),
        outline = Color(0xFF5A5A5A),
        outlineVariant = Color(0xFF232323),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        inverseSurface = Color(0xFFFFFFFF),
        inverseOnSurface = Color(0xFF000000),
        inversePrimary = Color(0xFF00FFFF),
        scrim = Color(0xFF000000),
    )

private val AppleMusicLight =
    lightColorScheme(
        primary = Color(0xFFD4213B),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFE1E0),
        onPrimaryContainer = Color(0xFF5C0A14),
        secondary = Color(0xFFFF4E6B),
        onSecondary = Color(0xFF000000),
        secondaryContainer = Color(0xFFFFDAD6),
        onSecondaryContainer = Color(0xFF40000A),
        tertiary = Color(0xFFFC3C44),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFFFFFFF),
        onBackground = Color(0xFF000000),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF000000),
        surfaceVariant = Color(0xFFF2F2F7),
        onSurfaceVariant = Color(0xFF3C3C43),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF2F2F7),
        surfaceContainer = Color(0xFFE5E5EA),
        surfaceContainerHigh = Color(0xFFD1D1D6),
        surfaceContainerHighest = Color(0xFFC7C7CC),
        outline = Color(0xFFC6C6C8),
        outlineVariant = Color(0xFFE5E5EA),
        error = Color(0xFFFF3B30),
        onError = Color(0xFF000000),
        inverseSurface = Color(0xFF000000),
        inverseOnSurface = Color(0xFFFFFFFF),
        inversePrimary = Color(0xFFFA2D48),
        scrim = Color(0xFF000000),
    )

private val AppleMusicDark =
    darkColorScheme(
        primary = Color(0xFFFA2D48),
        onPrimary = Color(0xFF000000),
        primaryContainer = Color(0xFF5C0A14),
        onPrimaryContainer = Color(0xFFFFC9CF),
        secondary = Color(0xFFFF4E6B),
        onSecondary = Color(0xFF000000),
        secondaryContainer = Color(0xFF4A0E18),
        onSecondaryContainer = Color(0xFFFFC9CF),
        tertiary = Color(0xFFFC3C44),
        onTertiary = Color(0xFF000000),
        background = Color(0xFF000000),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF000000),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF2C2C2E),
        onSurfaceVariant = Color(0xFFEBEBF5),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF1C1C1E),
        surfaceContainer = Color(0xFF2C2C2E),
        surfaceContainerHigh = Color(0xFF3A3A3C),
        surfaceContainerHighest = Color(0xFF48484A),
        outline = Color(0xFF38383A),
        outlineVariant = Color(0xFF2C2C2E),
        error = Color(0xFFFF453A),
        onError = Color(0xFF000000),
        inverseSurface = Color(0xFFFFFFFF),
        inverseOnSurface = Color(0xFF000000),
        inversePrimary = Color(0xFFFA2D48),
        scrim = Color(0xFF000000),
    )

/**
 * Returns the fixed scheme for [theme], or null for [BrandTheme.METRO] so the caller keeps using
 * the dynamic seed/materialkolor pipeline. Dark-only brands ignore [isDark] by design.
 */
fun brandColorScheme(
    theme: BrandTheme,
    isDark: Boolean,
    persistent: Boolean = true,
): ColorScheme? =
    when (theme) {
        BrandTheme.METRO -> if (!persistent) null else if (isDark) ElegantGoldDark else ElegantGoldLight
        BrandTheme.SPOTIFY -> SpotifyDark
        BrandTheme.DEEZER -> DeezerDark
        BrandTheme.TIDAL -> TidalDark
        BrandTheme.APPLE_MUSIC -> if (isDark) AppleMusicDark else AppleMusicLight
    }

/**
 * Resolves the brand scheme with the repo-wide precedence rules:
 * - when [persistent] is true, even [BrandTheme.METRO] locks the Obsidian & Gold palette;
 * - Spotify, Deezer and Tidal stay dark even when the system is light;
 * - pure black is applied to every brand except Deezer, whose identity forbids pure black.
 */
fun resolveBrandColorScheme(
    theme: BrandTheme,
    darkTheme: Boolean,
    pureBlack: Boolean,
    persistent: Boolean = true,
): ColorScheme? {
    val scheme = brandColorScheme(theme, darkTheme, persistent) ?: return null
    val effectiveDark = theme.isDarkOnly || darkTheme
    return if (effectiveDark && pureBlack && theme.supportsPureBlack) scheme.pureBlack() else scheme
}

/** True when [theme] must render dark regardless of the system/theme mode. */
fun brandThemeIsDark(
    theme: BrandTheme,
    darkTheme: Boolean,
): Boolean = theme.isDarkOnly || darkTheme

/**
 * Brand gradient stops used by player backgrounds, the mini player and lyrics when artwork colors
 * are disabled. Empty for Metro (artwork-derived gradient) and flat black for Tidal, whose brand
 * has no gradient.
 */
fun brandGradientColors(theme: BrandTheme): List<Color> =
    when (theme) {
        BrandTheme.METRO -> listOf(Color(0xFF090A0D), Color(0xFF1F1A10), Color(0xFFE8C882))
        BrandTheme.SPOTIFY -> listOf(Color(0xFF1DB954), Color(0xFF121212))
        BrandTheme.DEEZER -> listOf(Color(0xFFA238FF), Color(0xFFFF0092))
        BrandTheme.TIDAL -> listOf(Color(0xFF000000), Color(0xFF003738), Color(0xFF00FFFF))
        BrandTheme.APPLE_MUSIC -> listOf(Color(0xFFFF4E6B), Color(0xFFFF0436))
    }

/**
 * Background, surface and accent used by the settings preview. Apple Music needs both variants,
 * so its preview calls this twice (light and dark).
 */
fun brandPreviewColors(
    theme: BrandTheme,
    isDark: Boolean = false,
): List<Color> {
    val scheme = brandColorScheme(theme, isDark, persistent = true)
    return if (scheme != null) {
        listOf(scheme.background, scheme.surface, scheme.primary)
    } else {
        listOf(Color(0xFF090A0D), Color(0xFF14151B), DefaultThemeColor)
    }
}
