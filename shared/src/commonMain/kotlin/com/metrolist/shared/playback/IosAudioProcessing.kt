/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.playback

import com.metrolist.shared.youtube.playback.PlaybackResource

internal fun canUseIosAudioProcessingTap(
    resource: PlaybackResource?,
    url: String,
): Boolean {
    if (resource != null) return resource.isDirectFile || resource.isSabr
    val path = url.substringBefore('?').lowercase()
    return !path.endsWith(".m3u8") && !path.endsWith(".mpd")
}
