/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.model

fun playlistTotalDuration(
    songs: List<SongItem>,
    hasMoreSongs: Boolean,
    loadedSongCount: Int = songs.size,
): Long? =
    songs
        .takeIf { !hasMoreSongs && it.isNotEmpty() && it.size == loadedSongCount }
        ?.takeIf { it.all { song -> song.duration != null && song.duration > 0 } }
        ?.sumOf { requireNotNull(it.duration) }
