/*
 * Copyright (C) 2026 GeoL — G-Flow
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.state

private const val PAIS_DE_RESPALDO = "US"

// Países que YouTube Music acepta, comprobados uno a uno el 2026-12-26. A los demás les responde
// HTTP 400 en Inicio y en las búsquedas, y la app lo mostraba como un fallo de conexión.
private val paisesAtendidos: Set<String> =
    (
        "AE AM AR AT AU AZ BA BD BE BG BH BO BR BY CA CH CL CO CR CY CZ DE DK DO DZ EC EE EG ES FI FR GB " +
        "GE GH GR GT HK HN HR HU ID IE IL IN IQ IS IT JM JO JP KE KH KR KW KZ LA LB LI LK LT LU LV LY MA " +
        "MD ME MK MT MX MY NG NI NL NO NP NZ OM PA PE PG PH PK PL PR PT PY QA RO RS RU SA SE SG SI SK SN " +
        "SV TH TN TR TW TZ UA UG US UY VE VN YE ZA ZW"
    ).split(' ').toSet()

/** El país que se le pide a YouTube Music: el mismo si lo atiende; si no, Estados Unidos. */
internal fun paisParaYouTube(pais: String): String = if (pais in paisesAtendidos) pais else PAIS_DE_RESPALDO
