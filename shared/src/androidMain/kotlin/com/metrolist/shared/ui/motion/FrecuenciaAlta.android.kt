/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.motion

import androidx.compose.ui.Modifier
import androidx.compose.ui.preferredFrameRate

actual fun Modifier.frecuenciaAlta(): Modifier = this.preferredFrameRate(120f)
