/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.db.entities

import androidx.room3.Entity

@Entity(tableName = "history_stat_exclusion", primaryKeys = ["kind", "value"])
data class HistoryStatExclusion(
    val kind: String,
    val value: String,
    val encodedValue: String = value,
)
