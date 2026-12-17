/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.tv

internal data class TvReorderScrollTarget(
    val key: String,
    val previousIndex: Int,
) {
    fun listIndex(
        keys: List<String>,
        leadingItems: Int,
    ): Int? {
        val index = keys.indexOf(key)
        return index.takeIf { it >= 0 && it != previousIndex }?.plus(leadingItems)
    }
}
