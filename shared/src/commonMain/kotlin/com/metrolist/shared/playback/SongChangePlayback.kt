/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.playback

fun shouldPlayAfterSongChange(
    keepPaused: Boolean,
    hasCurrentSong: Boolean,
    playbackRequested: Boolean,
): Boolean = !keepPaused || !hasCurrentSong || playbackRequested
