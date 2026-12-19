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

/**
 * Available Now Playing visual skins ported from ReChord's aesthetic.
 */
enum class MetroChordPlayerSkin(
    val displayName: String,
    val shortLabel: String,
) {
    /** Classic Elegant Expressive Now Playing */
    DEFAULT("Clásico", "Default"),

    /** Gold/Obsidian spinning vinyl record with center artwork label & metallic tonearm */
    VINYL("Vinilo Clásico", "Vinyl"),

    /** Edge-to-edge picture-disc vinyl with subtle translucent grooves & metallic tonearm */
    PICTURE_DISC("Disco de Arte", "Picture Disc"),

    /** Curved-arc full-bleed cover art, curved seekbar & glowing word-by-word lyrics */
    POSTER("Póster Letras", "Poster"),
    ;

    fun next(): MetroChordPlayerSkin =
        when (this) {
            DEFAULT -> VINYL
            VINYL -> PICTURE_DISC
            PICTURE_DISC -> POSTER
            POSTER -> DEFAULT
        }

    fun nextReChord(): MetroChordPlayerSkin =
        when (this) {
            VINYL -> PICTURE_DISC
            PICTURE_DISC -> POSTER
            POSTER -> VINYL
            DEFAULT -> VINYL
        }
}

/**
 * Vinyl disc surface finish options.
 */
enum class VinylDiscFinish(
    val displayName: String,
    val baseColor: Color,
    val grooveTint: Color,
    val highlightColor: Color,
) {
    /** G-Flow: el disco toma el color de la portada que suena (predeterminado). */
    ARTWORK(
        displayName = "Color de la portada",
        baseColor = Color(0xFF17171A),
        grooveTint = Color(0xFF0A0A0C),
        highlightColor = Color(0xFF8C8C96),
    ),
    GOLD(
        displayName = "Oro Metálico",
        baseColor = Color(0xFFB59A48),
        grooveTint = Color(0xFF4A3D17),
        highlightColor = Color(0xFFFFF0A8),
    ),
    OBSIDIAN(
        displayName = "Vinilo Negro",
        baseColor = Color(0xFF17171A),
        grooveTint = Color(0xFF0A0A0C),
        highlightColor = Color(0xFF8C8C96),
    ),
    CRIMSON(
        displayName = "Carmesí",
        baseColor = Color(0xFF6B212A),
        grooveTint = Color(0xFF2D0D11),
        highlightColor = Color(0xFFFFB3BC),
    ),
    VIOLET(
        displayName = "Violeta Neon",
        baseColor = Color(0xFF3E2960),
        grooveTint = Color(0xFF1A102B),
        highlightColor = Color(0xFFD9B8FF),
    ),
    AMBER(
        displayName = "Ámbar Translúcido",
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
 * Dynamic palette derived from album artwork to tint the entire ReChord chrome.
 */
@Immutable
data class ReChordPalette(
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val surfaceButton: Color,
    val accent: Color,
    val accentSoft: Color,
    val onBackground: Color,
    val onBackgroundMuted: Color,
    val posterTintOverlay: Color,
) {
    companion object {
        /**
         * G-Flow: el tinte sale de la portada y, sin portada, de [fallbackColor] (el color principal de
         * la paleta de la app). Ya no se ancla al dorado de Elegant.
         */
        fun fromSeed(
            seedColor: Color,
            fallbackColor: Color,
        ): ReChordPalette {
            val obsidianBase = Color(0xFF0B0B0E)
            val safeSeed =
                if (seedColor == Color.Unspecified || seedColor.alpha < 0.1f) {
                    fallbackColor
                } else {
                    seedColor
                }
            val deepBg = lerp(obsidianBase, safeSeed, 0.44f)
            val bottomBg = lerp(obsidianBase, safeSeed, 0.18f)
            val buttonFill = lerp(Color(0xFF1A1B20), safeSeed, 0.28f).copy(alpha = 0.86f)
            val accent = lerp(safeSeed, Color.White, 0.30f)
            val accentSoft = lerp(safeSeed, Color.White, 0.55f)
            return ReChordPalette(
                backgroundTop = deepBg,
                backgroundBottom = bottomBg,
                surfaceButton = buttonFill,
                accent = accent,
                accentSoft = accentSoft,
                onBackground = Color(0xFFF5F5F7),
                onBackgroundMuted = Color(0xFFF5F5F7).copy(alpha = 0.64f),
                posterTintOverlay = lerp(Color(0xFF121216), safeSeed, 0.42f),
            )
        }
    }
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
