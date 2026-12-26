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
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect

/**
 * ¿Algún servicio de accesibilidad lee el contenido de la pantalla? Con uno encendido, Compose recorre
 * toda la pantalla en cada cuadro del scroll para avisarle, aunque solo mire ventanas (PixelCaps).
 * El ajuste ComposeSinLectores (build.gradle.kts) hace que Compose pregunte aquí primero.
 * Con TalkBack, control por voz, gestores de contraseñas o similares todo sigue como siempre.
 */
internal object LectoresPantalla {
    // Hasta revisar, se supone que sí: nunca se le quita nada a quien lo necesita.
    @Volatile
    private var alguien = true

    /** Lo llama el código de Compose; no cambiar el nombre ni la firma. */
    @JvmStatic
    fun hay(): Boolean = alguien

    fun revisar(context: Context) {
        val manager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        alguien = manager == null || manager.alguienLee()
    }

    private fun AccessibilityManager.alguienLee(): Boolean =
        isTouchExplorationEnabled ||
            getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK).any { servicio ->
                servicio.eventTypes and EVENTOS_DE_CONTENIDO != 0 ||
                    (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && servicio.isAccessibilityTool)
            }

    // Todo menos los avisos de ventana y de notificación, que no salen de Compose.
    private const val EVENTOS_DE_CONTENIDO =
        (
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                AccessibilityEvent.TYPE_WINDOWS_CHANGED or
                AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED
        ).inv()
}

/** Vuelve a revisar al regresar a la app y cuando se enciende o apaga un servicio. */
@Composable
internal fun VigilarLectoresPantalla() {
    val context = LocalContext.current.applicationContext
    LifecycleResumeEffect(context) {
        val manager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        val alCambiar = AccessibilityManager.AccessibilityStateChangeListener { LectoresPantalla.revisar(context) }
        val alExplorar = AccessibilityManager.TouchExplorationStateChangeListener { LectoresPantalla.revisar(context) }
        manager?.addAccessibilityStateChangeListener(alCambiar)
        manager?.addTouchExplorationStateChangeListener(alExplorar)
        LectoresPantalla.revisar(context)
        onPauseOrDispose {
            manager?.removeAccessibilityStateChangeListener(alCambiar)
            manager?.removeTouchExplorationStateChangeListener(alExplorar)
        }
    }
}
