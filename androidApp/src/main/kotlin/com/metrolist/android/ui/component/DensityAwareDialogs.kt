/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.android.ui.component

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.window.DialogProperties
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.Dialog

@Composable
fun DensityAwareDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(),
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val isTv = LocalIsTv.current
    Dialog(onDismissRequest, properties) {
        BackHandler(enabled = isTv && properties.dismissOnBackPress, onBack = onDismissRequest)
        CompositionLocalProvider(LocalDensity provides density, content = content)
    }
}
