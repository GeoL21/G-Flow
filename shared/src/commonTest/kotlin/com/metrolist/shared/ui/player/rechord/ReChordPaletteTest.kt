package com.metrolist.shared.ui.player.rechord

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import com.metrolist.shared.model.LyricsEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReChordPaletteTest {
    private val semillas =
        mapOf(
            "negra" to Color.Black,
            "gris" to Color(0xFF808080),
            "blanca" to Color.White,
            "roja" to Color.Red,
            "azul" to Color.Blue,
        )

    @Test
    fun colorsStayReadableOnEverySeed() {
        for ((nombre, semilla) in semillas) {
            val paleta = ReChordPalette.fromSeed(semilla, Color.Magenta)
            assertTrue(contrastRatio(paleta.accent, paleta.onAccent) >= 4.5f, "botón principal, $nombre")
            for (fondo in listOf(paleta.sheet, paleta.backgroundTop, paleta.backgroundBottom)) {
                val boton = paleta.surfaceButton.compositeOver(fondo)
                assertTrue(contrastRatio(paleta.onBackground, fondo) >= 4.5f, "título, $nombre")
                assertTrue(contrastRatio(paleta.onBackgroundMuted, fondo) >= 4.5f, "texto secundario, $nombre")
                assertTrue(contrastRatio(paleta.accent, boton) >= 4.5f, "texto sobre botón, $nombre")
            }
        }
    }

    @Test
    fun blurredBackdropKeepsTextReadableOnEveryCover() {
        val ancho = 72
        val alto = 144
        for ((nombre, semilla) in semillas) {
            val fuente = IntArray(ANCHO_FUENTE * ALTO_FUENTE) { semilla.toArgb() }
            val paleta = ReChordPalette.fromSeed(colorVivo(fuente), Color.Magenta)
            val fondo = difuminar(fuente, paleta)
            assertEquals(ancho * alto, fondo.size)
            for (y in 0 until alto) {
                val altura = (y + 0.5f) / alto
                val visto = conVelo(Color(fondo[y * ancho + ancho / 2]), altura)
                if (altura >= 0.36f) {
                    assertTrue(contrastRatio(paleta.onBackgroundMuted, visto) >= 4.5f, "texto en $altura, $nombre")
                    assertTrue(contrastRatio(paleta.accent, visto) >= 4.5f, "acento en $altura, $nombre")
                }
                if (altura >= 0.6f) {
                    val boton = paleta.surfaceButton.compositeOver(visto)
                    assertTrue(contrastRatio(paleta.accent, boton) >= 4.5f, "botón en $altura, $nombre")
                }
            }
        }
    }

    @Test
    fun grayCoversDoNotInventAColor() {
        assertEquals(0f, colorVivo(IntArray(100) { Color(0xFF808080).toArgb() }).hueAndSaturation().second)
        assertEquals(0f, colorVivo(IntArray(100) { Color.Black.toArgb() }).hueAndSaturation().second)
    }

    @Test
    fun missingSeedUsesTheFallback() {
        assertEquals(
            ReChordPalette.fromSeed(Color.Blue, Color.Red),
            ReChordPalette.fromSeed(Color.Unspecified, Color.Blue),
        )
    }
}

class ReproductorDatosTest {
    @Test
    fun qualityComesOnlyFromRealData() {
        assertEquals("OPUS · 256 kbps", calidadCorta("opus", "audio/webm", 256_000))
        assertEquals("AAC · 128 kbps", calidadCorta("mp4a.40.2", "audio/mp4", 128_500))
        assertEquals("MP3", calidadCorta(null, "audio/mpeg", null))
        assertEquals(null, calidadCorta(null, null, null))
    }

    @Test
    fun lyricsShowTheActiveLineAndTheNextTwo() {
        val letra = listOf("uno", "dos", "", "tres", "cuatro").mapIndexed { i, t -> LyricsEntry(time = i * 1000L, text = t) }
        assertEquals(listOf("uno", "dos", "tres"), letraEn(letra, 0L, 0, false).lineas)
        assertEquals(listOf("dos", "tres", "cuatro"), letraEn(letra, 1500L, 0, false).lineas)
        assertEquals(listOf("cuatro"), letraEn(letra, 9000L, 0, false).lineas)
        assertEquals(emptyList(), letraEn(emptyList(), 0L, 0, false).lineas)
    }
}
