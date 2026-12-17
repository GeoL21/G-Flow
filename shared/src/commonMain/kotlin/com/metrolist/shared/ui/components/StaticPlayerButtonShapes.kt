/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.components

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ToggleButtonShapes
import com.metrolist.shared.ui.player.asStaticShape

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal fun ToggleButtonShapes.withStaticCorners(): ToggleButtonShapes =
    copy(
        shape = shape.asStaticShape(),
        pressedShape = pressedShape.asStaticShape(),
        checkedShape = checkedShape.asStaticShape(),
    )
