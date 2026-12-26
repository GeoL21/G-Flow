/*
 * Copyright (C) 2026 DarwinSin (Darwin Pinargote Franco) — Elegant
 * Rehecho por GeoL en 2026 para G-Flow
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.player.rechord

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.TempoPitchControls
import com.metrolist.shared.ui.equalizer.MetroEqSheet
import com.metrolist.shared.ui.motion.Motion
import com.metrolist.shared.ui.playback.LocalPlaybackController

private val FORMA_HORIZONTAL = RoundedCornerShape(32.dp)

private val ALTO_SOMBRA = 150.dp
private val SOMBRA_SUPERIOR = Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent))

/** Escala de la portada al entrar un estilo nuevo. */
private const val ESCALA_ENTRADA = 0.9f

/** Studio, repetición A-B y diálogos: los abre el menú de tres puntos, fuera de la pantalla. */
@Stable
class EstadoStudio {
    var studio by mutableStateOf(ReChordStudioState())
    var verStudio by mutableStateOf(false)
    var verRuta by mutableStateOf(false)
    var verEcualizador by mutableStateOf(false)

    /** Marca A, luego B, y la tercera vez quita la repetición. */
    fun alternarBucle(progreso: Float) {
        val inicio = studio.abLoop.pointA
        val nuevo =
            when {
                studio.abLoop.isActive -> ABLoopState()
                inicio != null -> ABLoopState(pointA = inicio, pointB = progreso.coerceIn((inicio + 0.02f).coerceAtMost(1f), 1f))
                else -> ABLoopState(pointA = progreso.coerceIn(0f, 0.98f))
            }
        studio = studio.copy(abLoop = nuevo)
    }
}

@Composable
internal fun ElegantNowPlayingScreen(
    estilo: MetroChordPlayerSkin,
    acabado: VinylDiscFinish,
    datos: DatosReproductor,
    acciones: AccionesReproductor,
    fondo: FondoCalculado?,
    colorPortada: Color,
    estadoStudio: EstadoStudio,
    pipelineInfo: AudioPipelineInfo,
    lookAheadTracks: List<LookAheadTrackStatus>,
    modifier: Modifier = Modifier,
) {
    val deslizador = rememberDeslizador(datos.idCancion)
    val conSentido =
        remember(acciones, deslizador) {
            acciones.copy(
                anterior = {
                    deslizador.pedir(-1)
                    acciones.anterior()
                },
                siguiente = {
                    deslizador.pedir(1)
                    acciones.siguiente()
                },
            )
        }

    // Pausa: cada estilo parte de esta fracción (1 = reproduciendo, 0 = en pausa).
    val pulso =
        animateFloatAsState(
            targetValue = if (datos.reproduciendo) 1f else 0f,
            animationSpec = Motion.islandExpand(Motion.THRESHOLD_SCALE_ALPHA),
            label = "portadaPausa",
        )
    val entrada = remember { Animatable(1f) }
    val estiloPrevio = remember { arrayOf(estilo) }
    LaunchedEffect(estilo) {
        if (estiloPrevio[0] != estilo) {
            estiloPrevio[0] = estilo
            if (!Motion.reduced) {
                entrada.snapTo(ESCALA_ENTRADA)
                entrada.animateTo(1f, Motion.islandExpand(Motion.THRESHOLD_SCALE_ALPHA))
            }
        }
    }
    // De borde a borde nunca baja de 1: se verían los bordes de la portada.
    val escalaBorde = remember { { (1f + 0.08f * pulso.value + 0.8f * (1f - entrada.value)).coerceAtLeast(1f) } }
    val escalaCuadro = remember { { (0.90f + 0.10f * pulso.value) * entrada.value } }

    BoxWithConstraints(modifier.fillMaxSize().background(datos.paleta.backgroundBottom)) {
        val horizontal = maxWidth > maxHeight
        if (!estilo.isVinyl) FondoDifuminado(fondo, datos.paleta, Modifier.fillMaxSize())
        AnimatedContent(
            targetState = estilo,
            transitionSpec = { fadeIn(Motion.fadeIn()) togetherWith fadeOut(Motion.fadeIn()) },
            label = "estiloReproductor",
        ) { activo ->
            val disco: @Composable (Modifier) -> Unit = { m ->
                Tocadiscos(datos, acciones, activo, acabado, colorPortada, estadoStudio.studio.vinyl, m)
            }
            when {
                horizontal -> {
                    ReproductorHorizontal(datos, conSentido, activo, deslizador, escalaCuadro, disco)
                }

                activo.isVinyl -> {
                    ReproductorVinilo(datos, conSentido, disco)
                }

                activo == MetroChordPlayerSkin.POSTER -> {
                    PosterConArco(datos, conSentido, deslizador, escalaBorde)
                }

                activo == MetroChordPlayerSkin.PIXEL -> {
                    PixelExpresivo(datos, conSentido, deslizador, escalaCuadro)
                }

                else -> {
                    CaratulaTotal(datos, conSentido, deslizador, escalaBorde)
                }
            }
        }
        if (!horizontal && !estilo.isVinyl) {
            // Sombra bajo la hora y el botón de estilo: sin ella no se leen sobre portadas blancas.
            Spacer(Modifier.fillMaxWidth().height(ALTO_SOMBRA).background(SOMBRA_SUPERIOR))
            BotonEstilo(
                datos = datos,
                acciones = acciones,
                modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 10.dp, end = MARGEN_LATERAL),
            )
        }

        if (estadoStudio.verRuta) {
            AudioPipelineDialog(info = pipelineInfo, onDismiss = { estadoStudio.verRuta = false })
        }
        if (estadoStudio.verStudio) {
            ReChordAudioStudioDialog(
                studioState = estadoStudio.studio,
                lookAheadTracks = lookAheadTracks,
                currentProgress = datos.progreso(),
                accentColor = datos.paleta.accent,
                onUpdateState = { estadoStudio.studio = it },
                onDismiss = { estadoStudio.verStudio = false },
                onOpenEqualizer = {
                    estadoStudio.verStudio = false
                    estadoStudio.verEcualizador = true
                },
            )
        }
        if (estadoStudio.verEcualizador) {
            GFlowMetroEq(onDismiss = { estadoStudio.verEcualizador = false })
        }
    }
}

/** Horizontal: portada o disco a la izquierda y controles a la derecha, en todos los estilos. */
@Composable
private fun ReproductorHorizontal(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
    estilo: MetroChordPlayerSkin,
    deslizador: DeslizadorPortada,
    escala: () -> Float,
    disco: @Composable (Modifier) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BoxWithConstraints(Modifier.weight(0.9f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            if (estilo.isVinyl) {
                disco(Modifier.fillMaxSize())
            } else {
                PortadaDeslizable(
                    datos = datos,
                    acciones = acciones,
                    deslizador = deslizador,
                    escala = escala,
                    forma = if (estilo == MetroChordPlayerSkin.PIXEL) FORMA_PORTADA_PIXEL else FORMA_HORIZONTAL,
                    modifier = Modifier.size(minOf(maxWidth, maxHeight) - 32.dp),
                )
            }
        }
        BoxWithConstraints(Modifier.weight(1.1f).fillMaxHeight()) {
            // Con letra grande o ventanas bajas se desplaza; nunca se corta.
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight),
                verticalArrangement = Arrangement.Center,
            ) {
                Cabecera(datos, acciones) { BotonEstilo(datos, acciones, color = datos.paleta.surfaceButton) }
                if (estilo.isVinyl || estilo == MetroChordPlayerSkin.POSTER) {
                    LineaLetra(datos, acciones.letra, Modifier.padding(horizontal = MARGEN_LATERAL))
                }
                BarraProgreso(datos, acciones, ondulada = estilo.isVinyl || estilo == MetroChordPlayerSkin.PIXEL)
                FilaControles(datos, acciones, anchos = estilo == MetroChordPlayerSkin.PIXEL)
                if (estilo.isVinyl) {
                    BarraVolumen(
                        volumen = datos.volumen,
                        paleta = datos.paleta,
                        alCambiar = acciones.volumen,
                        modifier = Modifier.padding(horizontal = MARGEN_LATERAL).padding(bottom = 12.dp),
                    )
                }
                PildoraInferior(datos, acciones)
            }
        }
    }
}

/** El ecualizador real de la app (el mismo del menú del reproductor), abierto desde Studio. */
@Composable
private fun GFlowMetroEq(onDismiss: () -> Unit) {
    val controller = LocalPlaybackController.current
    val playbackState by controller.state.collectAsState()
    MetroEqSheet(
        onDismiss = onDismiss,
        varispeed = Settings.shared.varispeed,
        isAudioProcessingAvailable = playbackState.isAudioProcessingAvailable,
    ) { onBack ->
        TempoPitchControls(
            speed = playbackState.playbackSpeed,
            pitch = playbackState.playbackPitch,
            onSpeedChange = controller::setPlaybackSpeed,
            onPitchChange = if (playbackState.isPitchProcessingAvailable) controller::setPlaybackPitch else null,
            varispeed = Settings.shared.varispeed,
            onDone = onBack,
        )
    }
}
