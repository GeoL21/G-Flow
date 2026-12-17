/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.android.recognition

import com.metrolist.shared.model.SongItem
import com.metrolist.shared.recognition.RecognitionResult

internal fun SongItem.matchesRecognition(result: RecognitionResult): Boolean {
    fun String.normalized() = lowercase().filter { it.isLetterOrDigit() }

    val title = result.title.normalized()
    val artist = result.artist.normalized()
    return title.isNotEmpty() && artist.isNotEmpty() &&
        this.title.normalized() == title &&
        (artists.any { it.name.normalized() == artist } || artists.joinToString("") { it.name }.normalized() == artist)
}
