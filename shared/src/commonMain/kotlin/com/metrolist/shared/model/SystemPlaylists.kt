/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.model

internal fun PlaylistItem.isLikedMusicPlaylist(): Boolean = id.equals("LM", true) || id.equals("VLLM", true) || id.startsWith("LM:")

internal fun PlaylistItem.isSystemPlaylist(): Boolean =
    isLikedMusicPlaylist() || id.equals("RDPN", true) || id.equals("VLRDPN", true) ||
        id.equals("SE", true) || id.equals("VLSE", true)
