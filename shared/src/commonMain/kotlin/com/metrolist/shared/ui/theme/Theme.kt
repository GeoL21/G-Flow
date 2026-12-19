/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.theme

import com.metrolist.shared.ui.motion.rememberMotionScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.metrolist.shared.ui.haptics.MetrolistHapticsProvider

private val LightColors =
    lightColorScheme(
        primary = Color(0xFFB59347),
        onPrimary = Color(0xFF090A0D),
        secondary = Color(0xFFE8C882),
        onSecondary = Color(0xFF090A0D),
        background = Color(0xFFFAF6EE),
        onBackground = Color(0xFF141311),
        surface = Color(0xFFFFFDF8),
        onSurface = Color(0xFF141311),
        error = Color(0xFFB00020),
        onError = Color.White,
    )

private val DarkColors =
    darkColorScheme(
        primary = Color(0xFFE8C882),
        onPrimary = Color(0xFF090A0D),
        secondary = Color(0xFFC9A452),
        onSecondary = Color(0xFF090A0D),
        background = Color(0xFF090A0D),
        onBackground = Color(0xFFF6F1E7),
        surface = Color(0xFF121318),
        onSurface = Color(0xFFF6F1E7),
        error = Color(0xFFCF6679),
        onError = Color.Black,
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MetrolistTheme(
    useDarkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = if (useDarkTheme) DarkColors else LightColors

    val motionScheme = rememberMotionScheme()
    MaterialExpressiveTheme(
        colorScheme = animateColorScheme(colors, motionScheme),
        motionScheme = motionScheme,
        typography = Typography(),
        content = { MetrolistHapticsProvider(content) },
    )
}
