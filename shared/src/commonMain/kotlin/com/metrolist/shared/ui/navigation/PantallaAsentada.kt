/*
 * Copyright (C) 2026 GeoL — G-Flow
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.metrolist.shared.ui.motion.ESPERA_ARMADO_MS
import kotlinx.coroutines.delay

/** Espera de armado más 290 ms: PushPop ya recorrió el 98 % y lo que se arme aquí no corta el deslizamiento. */
private const val ENTRADA_MS = ESPERA_ARMADO_MS + 290L

/**
 * Falso mientras una pantalla de detalle está entrando. Lo pesado (filas, secciones) espera a que sea
 * verdadero para no armarse en pleno deslizamiento.
 *
 * Al regresar a una pantalla que ya había entrado es verdadero desde el primer cuadro: si las filas
 * llegaran tarde, la lista perdería su posición.
 */
@Composable
fun rememberPantallaAsentada(): Boolean {
    var asentada by rememberSaveable { mutableStateOf(false) }
    val animada = LocalNavVisibilityScope.current != null && rememberNavigationMotion().enabled
    if (!asentada && animada) {
        LaunchedEffect(Unit) {
            delay(ENTRADA_MS)
            asentada = true
        }
    }
    return asentada || !animada
}
