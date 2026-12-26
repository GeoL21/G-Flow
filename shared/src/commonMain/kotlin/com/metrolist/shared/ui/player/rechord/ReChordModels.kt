/*
 * Copyright (C) 2026 ReChord / BitChord / Mochy Music / Auris Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.player.rechord

import com.materialkolor.ktx.toHct
import com.materialkolor.ktx.toColor
import com.materialkolor.hct.Hct
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.gflow_finish_amber
import com.metrolist.shared.generated.resources.gflow_finish_artwork
import com.metrolist.shared.generated.resources.gflow_finish_black
import com.metrolist.shared.generated.resources.gflow_finish_crimson
import com.metrolist.shared.generated.resources.gflow_finish_gold
import com.metrolist.shared.generated.resources.gflow_finish_violet
import com.metrolist.shared.generated.resources.gflow_style_art_disc
import com.metrolist.shared.generated.resources.gflow_style_classic
import com.metrolist.shared.generated.resources.gflow_style_cover
import com.metrolist.shared.generated.resources.gflow_style_pixel
import com.metrolist.shared.generated.resources.gflow_style_poster
import com.metrolist.shared.generated.resources.gflow_style_vinyl
import org.jetbrains.compose.resources.StringResource
import kotlin.math.abs

/**
 * Estilos del reproductor. El ajuste guarda la posición en la lista: los estilos nuevos van al
 * final y los que ya existen no se mueven.
 */
enum class MetroChordPlayerSkin(
    val label: StringResource,
) {
    /** Portada de borde a borde que se desvanece en el fondo difuminado (predeterminado). */
    COVER(Res.string.gflow_style_cover),

    /** Portada arriba, progreso en arco y letra sincronizada. */
    POSTER(Res.string.gflow_style_poster),

    /** Portada cuadrada, barra ondulada y controles anchos. */
    PIXEL(Res.string.gflow_style_pixel),

    /** Disco con la carátula en el centro y brazo. */
    VINYL(Res.string.gflow_style_vinyl),

    /** Disco con la carátula de borde a borde. */
    PICTURE_DISC(Res.string.gflow_style_art_disc),

    /** Reproductor Material de Elegant. */
    DEFAULT(Res.string.gflow_style_classic),
    ;

    val isVinyl: Boolean get() = this == VINYL || this == PICTURE_DISC
}

/**
 * Vinyl disc surface finish options.
 */
enum class VinylDiscFinish(
    val label: StringResource,
    val baseColor: Color,
    val grooveTint: Color,
    val highlightColor: Color,
) {
    /** G-Flow: el disco toma el color de la portada que suena (predeterminado). */
    ARTWORK(
        label = Res.string.gflow_finish_artwork,
        baseColor = Color(0xFF17171A),
        grooveTint = Color(0xFF0A0A0C),
        highlightColor = Color(0xFF8C8C96),
    ),
    GOLD(
        label = Res.string.gflow_finish_gold,
        baseColor = Color(0xFFB59A48),
        grooveTint = Color(0xFF4A3D17),
        highlightColor = Color(0xFFFFF0A8),
    ),
    OBSIDIAN(
        label = Res.string.gflow_finish_black,
        baseColor = Color(0xFF17171A),
        grooveTint = Color(0xFF0A0A0C),
        highlightColor = Color(0xFF8C8C96),
    ),
    CRIMSON(
        label = Res.string.gflow_finish_crimson,
        baseColor = Color(0xFF6B212A),
        grooveTint = Color(0xFF2D0D11),
        highlightColor = Color(0xFFFFB3BC),
    ),
    VIOLET(
        label = Res.string.gflow_finish_violet,
        baseColor = Color(0xFF3E2960),
        grooveTint = Color(0xFF1A102B),
        highlightColor = Color(0xFFD9B8FF),
    ),
    AMBER(
        label = Res.string.gflow_finish_amber,
        baseColor = Color(0xFF8B5E2A),
        grooveTint = Color(0xFF3B260F),
        highlightColor = Color(0xFFFFDCA8),
    ),
}

private const val VINYL_GRAY_CHROMA = 8.0
private const val VINYL_MIN_CHROMA = 42.0
private const val VINYL_MIN_TONE = 42.0
private const val VINYL_MAX_TONE = 62.0

/** Colores con los que se dibuja el disco. */
@Immutable
data class VinylDiscColors(
    val baseColor: Color,
    val grooveTint: Color,
    val highlightColor: Color,
)

/**
 * Colores del disco: los acabados fijos usan los suyos; [VinylDiscFinish.ARTWORK] los saca de
 * [artworkColor] (el color dominante de la portada) y, si la portada no da color, queda negro.
 */
fun VinylDiscFinish.colorsFor(artworkColor: Color): VinylDiscColors {
    if (this == VinylDiscFinish.ARTWORK && artworkColor != Color.Unspecified && artworkColor.alpha >= 0.1f) {
        // Disco vivo: se sube la croma del color de la portada y se lleva a un tono medio.
        // Las portadas grises (croma baja) se quedan grises para no inventar un color.
        val hct = artworkColor.toHct()
        val chroma = if (hct.chroma < VINYL_GRAY_CHROMA) hct.chroma else maxOf(hct.chroma * 1.4, VINYL_MIN_CHROMA)
        val vivid = Hct.from(hct.hue, chroma, hct.tone.coerceIn(VINYL_MIN_TONE, VINYL_MAX_TONE)).toColor()
        return VinylDiscColors(
            baseColor = vivid,
            grooveTint = lerp(vivid, Color.Black, 0.45f),
            highlightColor = lerp(vivid, Color.White, 0.60f),
        )
    }
    return VinylDiscColors(baseColor, grooveTint, highlightColor)
}

/**
 * Colores del reproductor, sacados de la carátula con luminosidad fija (HSL): así se leen igual con
 * portadas negras, grises o blancas.
 */
@Immutable
data class ReChordPalette(
    /** Botón principal, íconos y barras. */
    val accent: Color,
    /** Texto e íconos sobre [accent]. */
    val onAccent: Color,
    /** Títulos y línea activa de la letra. */
    val onBackground: Color,
    /** Artista, tiempos y calidad. */
    val onBackgroundMuted: Color,
    /** Relleno de los botones secundarios. */
    val surfaceButton: Color,
    /** Fondo de las hojas inferiores. */
    val sheet: Color,
    /** Fondo sin carátula: de arriba abajo. */
    val backgroundTop: Color,
    val backgroundBottom: Color,
) {
    companion object {
        private const val MAX_SATURATION = 0.85f

        /** Sin portada, el tinte sale de [fallbackColor] (el color principal de la app). */
        fun fromSeed(
            seedColor: Color,
            fallbackColor: Color,
        ): ReChordPalette {
            val seed = if (seedColor == Color.Unspecified || seedColor.alpha < 0.1f) fallbackColor else seedColor
            val (hue, rawSaturation) = seed.hueAndSaturation()
            val saturation = rawSaturation.coerceAtMost(MAX_SATURATION)
            return ReChordPalette(
                accent = Color.hsl(hue, saturation, 0.84f),
                onAccent = Color.hsl(hue, saturation, 0.13f),
                onBackground = Color.hsl(hue, saturation * 0.5f, 0.97f),
                onBackgroundMuted = Color.hsl(hue, saturation * 0.5f, 0.85f),
                surfaceButton = Color.White.copy(alpha = BUTTON_ALPHA),
                sheet = Color.hsl(hue, saturation * 0.35f, 0.13f),
                backgroundTop = Color.hsl(hue, saturation * 0.5f, 0.15f),
                backgroundBottom = Color.hsl(hue, saturation * 0.2f, 0.06f),
            )
        }
    }
}

/** Los botones secundarios son blancos con esta opacidad, sin desenfoque detrás. */
internal const val BUTTON_ALPHA = 0.15f

/** Matiz (0–360) y saturación (0–1) en HSL. */
internal fun Color.hueAndSaturation(): Pair<Float, Float> {
    val max = maxOf(red, green, blue)
    val min = minOf(red, green, blue)
    val delta = max - min
    if (delta < 0.0001f) return 0f to 0f
    val lightness = (max + min) / 2f
    val sector =
        when (max) {
            red -> ((green - blue) / delta + 6f) % 6f
            green -> (blue - red) / delta + 2f
            else -> (red - green) / delta + 4f
        }
    return (sector * 60f).coerceIn(0f, 360f) to (delta / (1f - abs(2f * lightness - 1f)).coerceAtLeast(0.0001f)).coerceIn(0f, 1f)
}

/** Contraste WCAG entre dos colores opacos. */
internal fun contrastRatio(
    first: Color,
    second: Color,
): Float {
    val a = first.luminance() + 0.05f
    val b = second.luminance() + 0.05f
    return maxOf(a, b) / minOf(a, b)
}

/**
 * Live audio stream & pipeline diagnostics displayed beneath the track title and
 * inside the Audio Pipeline modal.
 */
@Immutable
data class AudioPipelineInfo(
    val source: String = "YouTube Music (InnerTubeX)",
    val format: String = "OPUS",
    val bitDepth: Int = 24,
    val sampleRateHz: Int = 48_000,
    val bitrateKbps: Int = 256,
    val channelsLabel: String = "Estéreo",
    val decoderName: String = "c2.android.opus.decoder",
    val decoderFormat: String = "Float32",
    val resamplerStatus: String = "Handled by Android · 48 kHz",
    val outputDeviceLabel: String = "This phone",
    val outputBadge: String = "High-Precision Audio",
    val fidelityScore: Int = 92,
    val qualityTitle: String = "High Quality",
    val qualitySubtitle: String = "Lossless-grade pipeline · Handled by Android",
    val losslessBadgeText: String = "Audio de alta fidelidad",
    val isLossless: Boolean = false,
    val isLiveRadio: Boolean = false,
) {
    val pcmDataRateKbps: Int
        get() = ((sampleRateHz.toLong() * bitDepth * 2) / 1000L).toInt()

    val sampleRateLabel: String
        get() {
            val khz = sampleRateHz / 1000.0
            return if (khz % 1.0 == 0.0) "${khz.toInt()} kHz" else "$khz kHz"
        }

    val compactMetadataLine: String
        get() =
            if (isLiveRadio) {
                "RADIO EN VIVO · $format · $bitrateKbps kbps · $channelsLabel"
            } else {
                "$format · $bitDepth bits · $sampleRateLabel · $bitrateKbps kbps · $channelsLabel"
            }
}
