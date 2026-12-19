/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.motion

import androidx.compose.ui.Modifier

/**
 * Pide 120 Hz cada vez que esta capa se vuelve a dibujar (la categoría "alta" de Android es 90 Hz
 * en este teléfono); en reposo no
 * pide nada y la pantalla puede bajar. En plataformas sin esa opción no hace nada.
 */
expect fun Modifier.frecuenciaAlta(): Modifier
