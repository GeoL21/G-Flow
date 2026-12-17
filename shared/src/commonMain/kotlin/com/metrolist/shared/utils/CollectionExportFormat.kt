/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.utils

import com.metrolist.shared.model.SongItem

enum class CollectionExportFormat(
    val extension: String,
    val mimeType: String,
) {
    CSV("csv", "text/csv"),
    M3U("m3u", "audio/x-mpegurl"),
    ;

    fun render(songs: List<SongItem>): String =
        when (this) {
            CSV -> {
                buildString {
                    appendLine("Title,Artist,Album,URL")
                    songs.forEach { song ->
                        appendLine(
                            listOf(
                                song.title,
                                song.artists.joinToString(", ") { it.name },
                                song.album?.name.orEmpty(),
                                song.exportUri,
                            ).joinToString(",", transform = ::csvCell),
                        )
                    }
                }
            }

            M3U -> {
                buildString {
                    appendLine("#EXTM3U")
                    songs.forEach { song ->
                        val label = "${song.artists.joinToString(", ") { it.name }} - ${song.title}".replace(m3uLineBreaks, " ")
                        appendLine("#EXTINF:${song.duration ?: -1},$label")
                        appendLine(song.exportUri)
                    }
                }
            }
        }
}

private val m3uLineBreaks = Regex("[\\r\\n]+")

private val SongItem.exportUri: String
    get() = if (isLocal) id else "https://music.youtube.com/watch?v=$id"
