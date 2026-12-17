/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.android.playback

internal suspend fun runWidgetPlaybackCommand(
    needsPromotion: Boolean,
    promote: suspend () -> Boolean,
    isCurrent: () -> Boolean,
    command: () -> Unit,
) {
    if (needsPromotion && !promote()) return
    if (isCurrent()) command()
}
