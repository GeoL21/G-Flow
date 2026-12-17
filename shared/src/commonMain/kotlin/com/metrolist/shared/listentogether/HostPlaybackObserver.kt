/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.listentogether

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest

internal suspend fun observeHostPlayback(
    changes: Flow<Boolean>,
    intervalMs: Long,
    publish: suspend () -> Unit,
) {
    changes.collectLatest { playing ->
        publish()
        while (playing) {
            delay(intervalMs)
            publish()
        }
    }
}
