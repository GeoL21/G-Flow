/*
 * Copyright (C) 2026 GeoL — G-Flow
 * Licencia: GPL-3.0
 */

package com.metrolist.android.ui

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.LifecycleResumeEffect

private const val RITMO_NORMAL_MS = 100L
private const val RITMO_TRANQUILO_MS = 1_000L

/**
 * Con cualquier servicio de accesibilidad encendido, Compose describe toda la pantalla cada 100 ms, aunque
 * el servicio no la lea (PixelCaps solo mira cambios de ventana). Si ninguno lee el contenido, se
 * describe una vez por segundo. Con TalkBack, control por voz o similares todo sigue como siempre.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun RitmoAccesibilidad() {
    val view = LocalView.current
    LifecycleResumeEffect(view) {
        val manager = view.context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager

        fun ajustar() {
            val ritmo = if (manager == null || manager.alguienLeeLaPantalla()) RITMO_NORMAL_MS else RITMO_TRANQUILO_MS
            (view as? RootForTest)?.setAccessibilityEventBatchIntervalMillis(ritmo)
        }
        val alCambiarEstado = AccessibilityManager.AccessibilityStateChangeListener { ajustar() }
        val alExplorar = AccessibilityManager.TouchExplorationStateChangeListener { ajustar() }
        manager?.addAccessibilityStateChangeListener(alCambiarEstado)
        manager?.addTouchExplorationStateChangeListener(alExplorar)
        ajustar()
        onPauseOrDispose {
            manager?.removeAccessibilityStateChangeListener(alCambiarEstado)
            manager?.removeTouchExplorationStateChangeListener(alExplorar)
        }
    }
}

private fun AccessibilityManager.alguienLeeLaPantalla(): Boolean =
    isTouchExplorationEnabled ||
        getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK).any { servicio ->
            servicio.eventTypes and EVENTOS_DE_CONTENIDO != 0 ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && servicio.isAccessibilityTool)
        }

private const val EVENTOS_DE_CONTENIDO =
    AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED or
        AccessibilityEvent.TYPE_VIEW_FOCUSED or
        AccessibilityEvent.TYPE_VIEW_SCROLLED or
        AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED
