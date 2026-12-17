/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.storage

fun audioCacheBudget(
    configuredBytes: Long,
    cachedBytes: Long,
    usableBytes: Long,
    reserveBytes: Long,
    additionalTemporaryBytes: Long = 0L,
    completedTemporaryBytes: Long = 0L,
): Long =
    minOf(
        if (configuredBytes < 0L) Long.MAX_VALUE else configuredBytes,
        (cachedBytes + usableBytes + completedTemporaryBytes - reserveBytes - additionalTemporaryBytes).coerceAtLeast(0L),
    )
