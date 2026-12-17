/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.utils

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged

suspend fun <T> Flow<T>.collectLatestWhileVisible(
    visible: Flow<Boolean>,
    action: suspend (T) -> Unit,
) {
    visible.distinctUntilChanged().collectLatest { active ->
        if (active) collectLatest(action)
    }
}
