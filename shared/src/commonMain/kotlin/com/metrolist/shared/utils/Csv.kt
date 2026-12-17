/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.utils

fun csvCell(value: String): String {
    val firstContent = value.indexOfFirst { !it.isWhitespace() }
    val dangerous =
        value.firstOrNull()?.let { it in "\t\r\n" } == true ||
            (firstContent >= 0 && value[firstContent] in "=+-@")
    val safeValue = if (dangerous) "'$value" else value
    return "\"${safeValue.replace("\"", "\"\"")}\""
}
