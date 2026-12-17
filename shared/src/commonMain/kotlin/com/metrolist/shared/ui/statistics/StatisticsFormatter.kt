/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.statistics

import kotlinx.datetime.LocalDate

internal expect class StatisticsFormatter(
    languageTag: String? = null,
) {
    fun number(value: Long): String

    fun date(value: LocalDate): String

    fun weekday(value: LocalDate): String

    fun month(value: LocalDate): String

    fun hour(value: Int): String
}
