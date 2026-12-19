/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.navigation

enum class NavigationPattern { Default, Expressive }

fun navigationPattern(
    source: Screen?,
    destination: Screen?,
): NavigationPattern =
    when {
        destination is Screen.Album && source != null &&
            source != Screen.Library && source != Screen.Downloads && source !is Screen.AutoPlaylist &&
            !(source is Screen.Playlist && source.id.startsWith("LP")) -> NavigationPattern.Expressive

        source is Screen.Artist && destination is Screen.AboutArtist && source.id == destination.id -> NavigationPattern.Expressive

        else -> NavigationPattern.Default
    }

data class NavigationChange(
    val source: Screen,
    val destination: Screen,
    val isPop: Boolean = false,
    /** G-Flow: cambio entre pestañas (Inicio, Buscar, Biblioteca…): se anima con un fundido corto. */
    val isTabSwitch: Boolean = false,
) {
    val pattern: NavigationPattern
        get() = if (isPop) navigationPattern(destination, source) else navigationPattern(source, destination)
}
