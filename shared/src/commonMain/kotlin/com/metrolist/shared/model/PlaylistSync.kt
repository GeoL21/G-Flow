/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.model

fun String.isSyncablePlaylistId(): Boolean {
    val id = removePrefix("VL")
    return !id.startsWith("auto:") && (id.isEditablePlaylistId() || id.startsWith("OLAK"))
}
