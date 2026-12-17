/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.state

expect val contentCountryCodes: Set<String>

internal expect val platformContentLanguageCodes: Set<String>

// Maps legacy codes such as iw to the tag the platform and bundled resources use.
internal expect fun canonicalLanguageTag(tag: String): String
