/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.components

internal class ModalSheetWindowState {
    private var wasRequested = false
    private var hasBeenVisible = false

    fun shouldMount(
        requestedVisible: Boolean,
        sheetVisible: Boolean,
    ): Boolean {
        // A new presentation needs a hidden window for anchor measurement, but later hidden frames must release it.
        if (requestedVisible && !wasRequested) hasBeenVisible = false
        wasRequested = requestedVisible
        if (sheetVisible) hasBeenVisible = true
        return sheetVisible || (requestedVisible && !hasBeenVisible)
    }
}
