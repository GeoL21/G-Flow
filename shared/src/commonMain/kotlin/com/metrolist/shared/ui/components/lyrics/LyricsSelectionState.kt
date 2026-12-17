/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */
package com.metrolist.shared.ui.components.lyrics

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
class LyricsSelectionState {
    var selectedIndices by mutableStateOf(emptySet<Int>())
        private set
    var limitReached by mutableStateOf(false)
        private set
    val isActive: Boolean get() = selectedIndices.isNotEmpty()

    fun select(index: Int) {
        if (index !in selectedIndices) toggle(index)
    }

    fun toggle(index: Int) {
        val next = toggleLyricsShareLine(selectedIndices, index)
        limitReached = next == selectedIndices
        selectedIndices = next
    }

    fun clear() {
        selectedIndices = emptySet()
        limitReached = false
    }
}
