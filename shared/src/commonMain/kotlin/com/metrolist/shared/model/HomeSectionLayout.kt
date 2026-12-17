/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.model

enum class HomeSectionLayout {
    GRID,
    VIDEOS,
    LIST,
}

fun List<YTItem>.homeSectionLayout(): HomeSectionLayout =
    when {
        isVideoShelf() -> HomeSectionLayout.VIDEOS
        isNotEmpty() && all { it is PlaylistItem || it is AlbumItem || it is PodcastItem || it is ArtistItem } -> HomeSectionLayout.GRID
        else -> HomeSectionLayout.LIST
    }
