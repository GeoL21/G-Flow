/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.playback

import kotlin.math.abs

data class PendingSeekPosition(
    val targetMs: Long,
    val previousPositionMs: Long,
) {
    fun isAcknowledged(
        positionMs: Long,
        renderedPositionMs: Long,
    ): Boolean {
        if (targetMs == previousPositionMs) return true
        return abs(positionMs - targetMs) < abs(positionMs - previousPositionMs) &&
            abs(renderedPositionMs - targetMs) < abs(renderedPositionMs - previousPositionMs)
    }
}
