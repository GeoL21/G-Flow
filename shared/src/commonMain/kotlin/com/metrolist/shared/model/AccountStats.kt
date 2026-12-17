/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.model

data class ArtistStat(
    val name: String,
    val playCount: Int,
)

data class SongStat(
    val title: String,
    val artist: String,
    val playCount: Int,
)
