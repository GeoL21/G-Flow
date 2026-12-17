/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.android.widget

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.metrolist.shared.settings.ThemePaletteStyle
import com.metrolist.shared.ui.theme.themeColorScheme

internal fun musicWidgetColorScheme(
    artworkSeed: Color?,
    isDark: Boolean,
    systemScheme: () -> ColorScheme,
): ColorScheme = artworkSeed?.let { themeColorScheme(it, isDark, ThemePaletteStyle.TONAL_SPOT) } ?: systemScheme()
