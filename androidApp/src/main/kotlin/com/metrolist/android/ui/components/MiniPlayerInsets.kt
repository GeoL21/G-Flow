/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.android.ui.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal data class MiniPlayerInsets(
    val bottomOffset: Dp,
    val contentBottomInset: Dp,
)

internal fun calculateNavigationContentInset(
    availableHeight: Dp,
    navigationContentHeight: Dp,
): Dp = (availableHeight - navigationContentHeight).coerceAtLeast(0.dp)

internal fun calculateMiniPlayerInsets(
    systemBottomInset: Dp,
    navigationBottomInset: Dp,
    navigationConsumesSpace: Boolean,
    playerHeight: Dp,
    playerBottomSpacing: Dp,
): MiniPlayerInsets {
    val bottomOffset = maxOf(systemBottomInset, navigationBottomInset) + playerBottomSpacing
    val consumedInset = if (navigationConsumesSpace) navigationBottomInset else 0.dp
    return MiniPlayerInsets(
        bottomOffset = bottomOffset,
        contentBottomInset = (playerHeight + bottomOffset - consumedInset).coerceAtLeast(0.dp),
    )
}
