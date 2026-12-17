/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */
package com.metrolist.shared.api.lyrics

import com.metrolist.innertubex.models.YouTubeClient
import kotlinx.serialization.json.JsonObject

data class YouTubeTranscriptWord(
    val text: String,
    val startMs: Long,
    val durationMs: Long = 0L,
)

data class YouTubeTranscriptCue(
    val text: String,
    val startMs: Long,
    val durationMs: Long,
    val words: List<YouTubeTranscriptWord>? = null,
)

interface YouTubeLyricsApi {
    suspend fun watchNext(videoId: String): JsonObject

    suspend fun browse(browseId: String): JsonObject

    suspend fun browse(
        client: YouTubeClient,
        browseId: String,
    ): JsonObject = browse(browseId)

    suspend fun player(videoId: String): JsonObject

    suspend fun transcript(videoId: String): List<YouTubeTranscriptCue>

    suspend fun getText(url: String): String
}
