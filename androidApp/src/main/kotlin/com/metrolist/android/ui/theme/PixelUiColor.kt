/*
 * G-Flow — Software desarrollado por GeoL, basado en Elegant.
 * Licencia: GPL-3.0
 */

package com.metrolist.android.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.materialkolor.ktx.toColor
import com.materialkolor.ktx.toHct

/** PixelUI: los acentos llevan ≈ +10 % de croma sobre Material You; las superficies quedan neutras. */
private const val PIXELUI_CHROMA = 1.10

private fun Color.withChroma(factor: Double): Color {
    val hct = toHct()
    return hct.withChroma(hct.chroma * factor).toColor().copy(alpha = alpha)
}

/** Sube la croma de primary/secondary/tertiary y sus contenedores; no toca superficies ni textos neutros. */
fun ColorScheme.withPixelUiChroma(factor: Double = PIXELUI_CHROMA): ColorScheme =
    copy(
        primary = primary.withChroma(factor),
        primaryContainer = primaryContainer.withChroma(factor),
        inversePrimary = inversePrimary.withChroma(factor),
        secondary = secondary.withChroma(factor),
        secondaryContainer = secondaryContainer.withChroma(factor),
        tertiary = tertiary.withChroma(factor),
        tertiaryContainer = tertiaryContainer.withChroma(factor),
        surfaceTint = surfaceTint.withChroma(factor),
    )
