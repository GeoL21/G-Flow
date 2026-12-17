/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.android.playback

import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.isLive

internal fun playbackDurationMs(
    backendDurationMs: Long,
    selectedSong: SongItem?,
    playbackPrepared: Boolean,
    isLive: Boolean = selectedSong?.isLive == true,
): Long =
    if (isLive) {
        0L
    } else {
        backendDurationMs.takeIf { playbackPrepared && it >= 0L }
            ?: selectedSong?.duration?.times(1_000L)?.coerceAtLeast(0L)
            ?: 0L
    }
