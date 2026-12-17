/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf

val LocalIsTv: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }

val LocalIsInPipMode: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }

val LocalPlayerImmersiveMode: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }
