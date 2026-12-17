/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.db

import com.metrolist.shared.db.entities.Event

suspend fun MusicDatabase.deleteHistoryEvents(
    events: List<Event>,
    removeRemote: (suspend (List<String>) -> Unit)? = null,
) {
    if (events.isEmpty()) return
    val tokens = events.mapNotNull { it.remoteFeedbackToken?.takeIf(String::isNotBlank) }.distinct()
    if (tokens.isNotEmpty()) removeRemote?.invoke(tokens)
    withDatabaseTransaction {
        events.forEach { dao().delete(it) }
    }
}
