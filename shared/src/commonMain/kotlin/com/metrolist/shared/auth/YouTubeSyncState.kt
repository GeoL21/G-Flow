/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.auth

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object YouTubeSyncState {
    class Failure internal constructor(
        val operation: String,
        val retry: suspend () -> Unit,
    )

    private val pending = MutableStateFlow<Map<String, Failure>>(emptyMap())
    val failures = pending.asStateFlow()

    fun failed(
        operation: String,
        retry: suspend () -> Unit,
    ) {
        pending.update { if (operation in it) it else it + (operation to Failure(operation, retry)) }
    }

    fun succeeded(operation: String) {
        pending.update { it - operation }
    }

    fun clear() {
        pending.value = emptyMap()
    }
}
