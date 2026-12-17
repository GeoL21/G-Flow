/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.utils

private val playbackCountLabel = Regex("[\\s\u00a0\u202f]+(?:views?|plays?)\\s*$", RegexOption.IGNORE_CASE)

fun String.withoutPlaybackCountLabel(): String = replace(playbackCountLabel, "").trim()
