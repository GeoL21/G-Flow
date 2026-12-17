/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.navigation

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.metrolist.shared.utils.isDesktop

val LocalUseDesktopUi = staticCompositionLocalOf { isDesktop }

val DesktopContentMaxWidth = 1200.dp

fun AdaptiveLayout.withPointerInput(hasPointer: Boolean): AdaptiveLayout =
    if (hasPointer && formFactor == AdaptiveFormFactor.TOUCH && widthBreakpoint >= AdaptiveWidthBreakpoint.EXPANDED) {
        copy(formFactor = AdaptiveFormFactor.DESKTOP)
    } else {
        this
    }
