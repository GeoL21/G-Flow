/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.android.widget

internal fun turntableWidgetPadding(
    width: Int,
    height: Int,
): Pair<Float, Float> {
    val side = minOf(width, height)
    return 4 + (width - side) / 2f to 4 + (height - side) / 2f
}
