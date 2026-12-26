/*
 * Copyright (C) 2026 DarwinSin (Darwin Pinargote Franco) — Elegant
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.player.rechord

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.gflow_live
import com.metrolist.shared.model.LyricsEntry
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.player.LocalPlayerPositionActive
import com.metrolist.shared.ui.player.PlayerDownload
import com.metrolist.shared.viewmodels.PlayerViewModel
import com.metrolist.shared.youtube.playback.PlaybackResource
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/**
 * Computes the active lyric line, active word index (using true word-by-word
 * timestamps when available, or smooth proportional fallback), and secondary
 * translation/romanization line for the Poster & Vinyl skins.
 */
data class ActiveLyricSnapshot(
    val lineText: String = "",
    val activeWordIndex: Int = -1,
    val secondaryText: String? = null,
)

fun resolveActiveLyric(
    lyrics: List<LyricsEntry>,
    positionMs: Long,
    offsetMs: Int,
): ActiveLyricSnapshot {
    if (lyrics.isEmpty()) return ActiveLyricSnapshot()
    val adjusted = positionMs + offsetMs
    val idx = lyrics.indexOfLast { it.time <= adjusted }
    if (idx < 0) {
        return ActiveLyricSnapshot(
            lineText = lyrics.firstOrNull()?.text.orEmpty(),
            activeWordIndex = -1,
            secondaryText = lyrics.firstOrNull()?.let { it.romanizedText ?: it.translatedText },
        )
    }

    val entry = lyrics[idx]
    val nextTime = lyrics.getOrNull(idx + 1)?.time ?: entry.endTime ?: (entry.time + 4_000L)
    val wordCount = entry.text.trim().split(Regex("\\s+")).count { it.isNotEmpty() }

    val activeWord =
        if (!entry.words.isNullOrEmpty()) {
            entry.words.indexOfLast { it.startTime <= adjusted }.coerceIn(-1, wordCount - 1)
        } else if (wordCount > 0 && nextTime > entry.time) {
            val fraction = ((adjusted - entry.time).toFloat() / (nextTime - entry.time)).coerceIn(0f, 0.999f)
            (fraction * wordCount).toInt()
        } else {
            -1
        }

    return ActiveLyricSnapshot(
        lineText = entry.text,
        activeWordIndex = activeWord,
        secondaryText = entry.romanizedText ?: entry.translatedText,
    )
}

fun formatElegantTime(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000L).toInt()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    val secStr = if (seconds < 10) "0$seconds" else "$seconds"
    return "$minutes:$secStr"
}

/**
 * Builds realistic live AudioPipelineInfo from Elegant's current track/radio state.
 */
fun buildElegantPipelineInfo(
    isLiveRadio: Boolean,
    isLocalFile: Boolean,
    outputDeviceName: String?,
): AudioPipelineInfo {
    val resolvedDevice = outputDeviceName?.takeIf { it.isNotBlank() } ?: "This phone"
    return when {
        isLiveRadio -> AudioPipelineInfo(
            source = "Radio en vivo (Radio-Browser)",
            format = "AAC / MP3",
            bitDepth = 16,
            sampleRateHz = 44_100,
            bitrateKbps = 128,
            channelsLabel = "Estéreo",
            decoderName = "c2.android.aac.decoder",
            decoderFormat = "Float32",
            resamplerStatus = "Live Stream · Handled by Android",
            outputDeviceLabel = resolvedDevice,
            outputBadge = "Live Radio Stream",
            fidelityScore = 78,
            qualityTitle = "Live Broadcast",
            qualitySubtitle = "Streaming radio · Handled by Android",
            losslessBadgeText = "Radio en vivo · motor de audio de G-Flow",
            isLossless = false,
            isLiveRadio = true,
        )

        isLocalFile -> AudioPipelineInfo(
            source = "Local Storage",
            format = "FLAC",
            bitDepth = 24,
            sampleRateHz = 48_000,
            bitrateKbps = 1634,
            channelsLabel = "Estéreo",
            decoderName = "c2.android.flac.decoder",
            decoderFormat = "Float32",
            resamplerStatus = "Original rate · Handled by Android",
            outputDeviceLabel = resolvedDevice,
            outputBadge = "High-Precision Wired",
            fidelityScore = 100,
            qualityTitle = "Original Quality",
            qualitySubtitle = "Original quality · Handled by Android",
            losslessBadgeText = "Audio sin pérdida de alta resolución",
            isLossless = true,
            isLiveRadio = false,
        )

        else -> AudioPipelineInfo(
            source = "YouTube Music (InnerTubeX)",
            format = "OPUS",
            bitDepth = 24,
            sampleRateHz = 48_000,
            bitrateKbps = 256,
            channelsLabel = "Estéreo",
            decoderName = "c2.android.opus.decoder",
            decoderFormat = "Float32",
            resamplerStatus = "48 kHz Native · Handled by Android",
            outputDeviceLabel = resolvedDevice,
            outputBadge = "High-Precision Stream",
            fidelityScore = 92,
            qualityTitle = "High Quality",
            qualitySubtitle = "InnerTubeX high-bitrate stream · Handled by Android",
            losslessBadgeText = "Audio de alta resolución",
            isLossless = false,
            isLiveRadio = false,
        )
    }
}

/** Línea activa y las dos que siguen; antes de la primera línea muestra las primeras. */
internal fun letraEn(
    letra: List<LyricsEntry>,
    posicionMs: Long,
    desfaseMs: Int,
    cargando: Boolean,
): LetraReproductor {
    if (letra.isEmpty()) return LetraReproductor(cargando = cargando)
    val indice = letra.indexOfLast { it.time <= posicionMs + desfaseMs }.coerceAtLeast(0)
    val activa = letra[indice]
    val siguientes =
        letra
            .asSequence()
            .drop(indice + 1)
            .map { it.text.trim() }
            .filter { it.isNotEmpty() }
            .take(2)
    return LetraReproductor(
        indice = indice,
        lineas = listOf(activa.text.trim().ifEmpty { "♪" }) + siguientes,
        secundaria = activa.romanizedText ?: activa.translatedText,
    )
}

/**
 * Conecta la pantalla con [PlayerViewModel]. La posición se guarda aparte y solo se
 * lee al dibujar: aquí no se recompone nada mientras la canción avanza.
 */
@Composable
internal fun ElegantPlayerHost(
    skin: MetroChordPlayerSkin,
    vinylFinish: VinylDiscFinish,
    viewModel: PlayerViewModel,
    uiState: PlayerViewModel.PlayerUiState,
    currentSong: PlayerViewModel.SongUiModel?,
    isLiked: Boolean,
    volume: Float,
    playbackResource: PlaybackResource?,
    descarga: PlayerDownload?,
    studio: EstadoStudio,
    outputDeviceName: String?,
    onVolumeChange: (Float) -> Unit,
    onPalette: (ReChordPalette, Color) -> Unit,
    onSwitchSkin: () -> Unit,
    onMoreClick: () -> Unit,
    onLyricsClick: () -> Unit,
    onOutputClick: () -> Unit,
    onQueueClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visible = LocalPlayerPositionActive.current
    val posicion = remember(currentSong?.id) { mutableLongStateOf(viewModel.currentPosition.value.coerceAtLeast(0L)) }
    val durationMs =
        (if (currentSong?.id == uiState.currentSong?.id) uiState.duration else currentSong?.duration ?: 0L)
            .coerceAtLeast(0L)
    val latestDurationMs by rememberUpdatedState(durationMs)
    val isLive = uiState.isLive
    val latestIsLive by rememberUpdatedState(isLive)
    val loopActive = studio.studio.abLoop.isActive

    // Oculto solo sigue corriendo si hay una repetición A-B que cumplir.
    LaunchedEffect(currentSong?.id, uiState.isPlaying, visible, loopActive) {
        while (visible || loopActive) {
            val pos = viewModel.currentPosition.value.coerceAtLeast(0L)
            posicion.longValue = pos
            val loop = studio.studio.abLoop
            val dur = latestDurationMs
            if (!latestIsLive && dur > 0L && loop.isActive && pos >= (loop.pointB!! * dur).toLong()) {
                viewModel.seekToPosition((loop.pointA!! * dur).toLong())
            }
            delay(if (uiState.isPlaying) 100L else 450L)
        }
    }

    val liveLabel = stringResource(Res.string.gflow_live)
    val progreso =
        remember(posicion) {
            {
                val dur = latestDurationMs
                if (dur > 0L && !latestIsLive) (posicion.longValue.toFloat() / dur).coerceIn(0f, 1f) else 0f
            }
        }
    val textoTiempo =
        remember(posicion, isLive, liveLabel) {
            derivedStateOf { if (isLive) liveLabel else formatElegantTime(posicion.longValue) }
        }
    val tiempo = remember(textoTiempo) { { textoTiempo.value } }
    val letra by remember(posicion, uiState.lyrics, uiState.lyricsOffsetMs, uiState.isLyricsLoading) {
        derivedStateOf { letraEn(uiState.lyrics, posicion.longValue, uiState.lyricsOffsetMs, uiState.isLyricsLoading) }
    }
    val palabra =
        remember(posicion, uiState.lyrics, uiState.lyricsOffsetMs) {
            derivedStateOf { resolveActiveLyric(uiState.lyrics, posicion.longValue, uiState.lyricsOffsetMs).activeWordIndex }
        }
    val palabraActiva = remember(palabra) { { palabra.value } }

    val colorApp = MaterialTheme.colorScheme.primary
    val cola = uiState.queueItems
    val siguiente = cola.getOrNull(uiState.currentQueueIndex + 1).takeIf { uiState.currentQueueIndex >= 0 }
    val anterior = cola.getOrNull(uiState.currentQueueIndex - 1)
    val vecinas = remember(siguiente?.thumbnail, anterior?.thumbnail) { listOfNotNull(siguiente?.thumbnail, anterior?.thumbnail) }
    val fondo by rememberFondo(currentSong?.thumbnail, vecinas, colorApp)
    val semilla = fondo?.semilla ?: if (currentSong?.thumbnail.isNullOrBlank()) colorApp else uiState.dominantColor
    val paleta = remember(semilla, colorApp) { ReChordPalette.fromSeed(semilla, colorApp) }
    SideEffect { onPalette(paleta, semilla) }

    val recurso = playbackResource?.takeIf { it.videoId == currentSong?.id }
    val isLocalFile = currentSong?.id?.startsWith("local:") == true
    val calidad = remember(recurso) { recurso?.let { calidadCorta(it.codecs, it.mimeType, it.bitrate) } }
    val pipelineInfo =
        remember(isLive, isLocalFile, outputDeviceName, recurso) {
            val base = buildElegantPipelineInfo(isLive, isLocalFile, outputDeviceName)
            // Donde se conoce el dato real, manda sobre el texto fijo de Elegant.
            base.copy(
                format = calidadCorta(recurso?.codecs, recurso?.mimeType, null) ?: base.format,
                bitrateKbps = recurso?.bitrate?.takeIf { it >= 1000 }?.div(1000) ?: base.bitrateKbps,
                sampleRateHz = recurso?.sampleRate?.takeIf { it > 0 } ?: base.sampleRateHz,
            )
        }
    val lookAheadTracks =
        remember(currentSong?.id, currentSong?.title, uiState.isPlaying) {
            listOfNotNull(
                currentSong?.let {
                    LookAheadTrackStatus(title = it.title, isReady = true, label = if (uiState.isPlaying) "ACTIVA" else "LISTA")
                },
            )
        }

    val datos =
        DatosReproductor(
            idCancion = currentSong?.id,
            titulo = currentSong?.title.orEmpty(),
            artista = remember(currentSong?.artists) { currentSong?.artists?.joinToString(", ") { it.name }.orEmpty() },
            portada = currentSong?.thumbnail,
            album = currentSong?.album,
            siguiente = siguiente?.title,
            reproduciendo = uiState.isPlaying,
            visible = visible,
            meGusta = isLiked,
            enVivo = isLive,
            duracion = if (isLive) "∞" else formatElegantTime(durationMs),
            calidad = calidad,
            volumen = volume,
            letra = letra,
            bucle = studio.studio.abLoop,
            deslizar = Settings.shared.gflowSwipeCover,
            descarga = descarga?.state,
            paleta = paleta,
            progreso = progreso,
            tiempo = tiempo,
            palabraActiva = palabraActiva,
        )
    val alVolumen by rememberUpdatedState(onVolumeChange)
    val alDescargar by rememberUpdatedState(descarga?.onClick)
    val alEstilo by rememberUpdatedState(onSwitchSkin)
    val alMenu by rememberUpdatedState(onMoreClick)
    val alLetra by rememberUpdatedState(onLyricsClick)
    val alSalida by rememberUpdatedState(onOutputClick)
    val alCola by rememberUpdatedState(onQueueClick)
    val acciones =
        remember(viewModel) {
            AccionesReproductor(
                cambiarEstilo = { alEstilo() },
                masOpciones = { alMenu() },
                meGusta = { viewModel.toggleLike() },
                descargar = { alDescargar?.invoke() },
                anterior = { viewModel.previous() },
                reproducirPausar = { viewModel.togglePlayPause() },
                siguiente = { viewModel.next() },
                buscar = { fraccion ->
                    val dur = latestDurationMs
                    if (dur > 0L && !latestIsLive) viewModel.seekToPosition((fraccion * dur).toLong())
                },
                volumen = { alVolumen(it) },
                letra = { alLetra() },
                salida = { alSalida() },
                cola = { alCola() },
            )
        }

    ElegantNowPlayingScreen(
        estilo = skin,
        acabado = vinylFinish,
        datos = datos,
        acciones = acciones,
        fondo = fondo,
        colorPortada = semilla,
        estadoStudio = studio,
        pipelineInfo = pipelineInfo,
        lookAheadTracks = lookAheadTracks,
        modifier = modifier,
    )
}
