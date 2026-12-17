/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.utils

class ArtworkPrefetchWindow<T>(
    private val enqueue: (String) -> T,
    private val dispose: (T) -> Unit,
) {
    private val requests = mutableMapOf<String, T>()

    fun update(urls: List<String>) {
        val wanted = urls.toSet()
        val departing = requests.keys.filterNot { it in wanted }
        departing.forEach { requests.remove(it)?.let(dispose) }
        urls.forEach { url -> requests.getOrPut(url) { enqueue(url) } }
    }

    fun clear() {
        requests.values.forEach(dispose)
        requests.clear()
    }
}
