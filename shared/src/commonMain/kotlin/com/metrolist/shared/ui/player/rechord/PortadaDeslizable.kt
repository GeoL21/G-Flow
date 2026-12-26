/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.player.rechord

import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.motion.Motion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Parte del ancho que hay que recorrer (contando el impulso) para pasar de canción. */
private const val UMBRAL_CAMBIO = 0.35f

/** Segundos de impulso que se suman a la posición al soltar. */
private const val PROYECCION_S = 0.15f
private const val ESPERA_CAMBIO_MS = 1_200L

/**
 * Posición horizontal de la portada. Un solo valor para arrastrar y para el resorte: un toque a
 * mitad de camino lo detiene y sigue desde ahí, sin saltos.
 */
@Stable
internal class DeslizadorPortada(
    private val ambito: CoroutineScope,
) {
    var x by mutableFloatStateOf(0f)
        private set
    var ancho = 1f
    private var velocidad = 0f
    private var animacion: Job? = null
    private var direccion = 1
    private var olvido: Job? = null

    fun tomar() {
        animacion?.cancel()
        velocidad = 0f
    }

    fun mover(delta: Float) {
        x += delta
    }

    private suspend fun irA(destino: Float) {
        animate(x, destino, velocidad, Motion.snappy(Motion.THRESHOLD_POSITION_PX)) { valor, v ->
            x = valor
            velocidad = v
        }
        velocidad = 0f
    }

    fun volver(impulso: Float) {
        velocidad = impulso
        animacion?.cancel()
        animacion = ambito.launch { irA(0f) }
    }

    /** Sigue hacia afuera y pide el cambio; si no hay otra canción, la portada regresa. */
    fun soltar(
        impulso: Float,
        siguiente: () -> Unit,
        anterior: () -> Unit,
    ) {
        val final = x + impulso * PROYECCION_S
        if (abs(final) <= ancho * UMBRAL_CAMBIO) {
            volver(impulso)
            return
        }
        velocidad = impulso
        pedir(if (final < 0f) 1 else -1)
        if (final < 0f) siguiente() else anterior()
        animacion?.cancel()
        animacion =
            ambito.launch {
                val salida = launch { irA(if (final < 0f) -ancho else ancho) }
                delay(ESPERA_CAMBIO_MS)
                salida.cancel()
                irA(0f)
            }
    }

    /** Recuerda hacia dónde se pidió el cambio; si la canción no cambia, se olvida. */
    fun pedir(sentido: Int) {
        direccion = sentido
        olvido?.cancel()
        olvido =
            ambito.launch {
                delay(ESPERA_CAMBIO_MS)
                direccion = 1
            }
    }

    /** La canción cambió: la portada nueva entra por el lado contrario al que salió la anterior. */
    fun entrar() {
        animacion?.cancel()
        if (Motion.reduced) {
            x = 0f
            velocidad = 0f
        } else {
            val entrada = x + direccion * ancho
            x = if (abs(entrada) < ancho * 0.3f) direccion * ancho * 0.3f else entrada
            animacion = ambito.launch { irA(0f) }
        }
        direccion = 1
    }
}

@Composable
internal fun rememberDeslizador(idCancion: String?): DeslizadorPortada {
    val ambito = rememberCoroutineScope()
    val deslizador = remember { DeslizadorPortada(ambito) }
    val primera = remember { arrayOf(idCancion) }
    LaunchedEffect(idCancion) {
        if (primera[0] != idCancion) {
            primera[0] = idCancion
            deslizador.entrar()
        }
    }
    return deslizador
}

/**
 * Portada que pasa de canción al deslizarla. Empieza a seguir al dedo a los 10 dp y solo si el gesto
 * es horizontal: el vertical queda libre para cerrar el reproductor.
 *
 * @param desvanecerDesde altura (0–1) donde empieza a desvanecerse hasta el borde inferior.
 * @param escala se lee al dibujar.
 */
@Composable
internal fun PortadaDeslizable(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
    deslizador: DeslizadorPortada,
    escala: () -> Float,
    modifier: Modifier = Modifier,
    forma: Shape = RectangleShape,
    desvanecerDesde: Float? = null,
) {
    val accionesActuales by rememberUpdatedState(acciones)
    Box(
        modifier.onSizeChanged { deslizador.ancho = it.width.toFloat().coerceAtLeast(1f) }.then(
            if (!datos.deslizar) {
                Modifier
            } else {
                Modifier.pointerInput(deslizador) {
                    val umbral = Motion.TOUCH_SLOP_DP.dp.toPx()
                    awaitEachGesture {
                        val inicio = awaitFirstDown(requireUnconsumed = false)
                        val seguidor = VelocityTracker()
                        var arrastrando = false
                        var dx = 0f
                        var dy = 0f
                        while (true) {
                            val cambio = awaitPointerEvent().changes.firstOrNull { it.id == inicio.id } ?: break
                            if (!arrastrando && cambio.isConsumed) break
                            val paso = cambio.positionChange()
                            seguidor.addPosition(cambio.uptimeMillis, cambio.position)
                            if (!cambio.pressed) break
                            if (arrastrando) {
                                cambio.consume()
                                deslizador.mover(paso.x)
                            } else {
                                dx += paso.x
                                dy += paso.y
                                if (abs(dy) > umbral && abs(dy) >= abs(dx)) break
                                if (abs(dx) > umbral) {
                                    arrastrando = true
                                    deslizador.tomar()
                                    cambio.consume()
                                }
                            }
                        }
                        if (arrastrando) {
                            deslizador.soltar(
                                impulso = seguidor.calculateVelocity().x,
                                siguiente = accionesActuales.siguiente,
                                anterior = accionesActuales.anterior,
                            )
                        }
                    }
                }
            },
        ),
    ) {
        val capa =
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = deslizador.x
                    val e = escala()
                    scaleX = e
                    scaleY = e
                    shape = forma
                    clip = forma != RectangleShape
                    // Se pinta una vez en su propia capa; los gestos solo la mueven.
                    compositingStrategy = CompositingStrategy.Offscreen
                }.then(
                    if (desvanecerDesde == null) {
                        Modifier
                    } else {
                        Modifier.drawWithContent {
                            drawContent()
                            drawRect(
                                Brush.verticalGradient(desvanecerDesde to Color.Black, 1f to Color.Transparent),
                                blendMode = BlendMode.DstIn,
                            )
                        }
                    },
                )
        if (datos.portada.isNullOrBlank()) {
            // Sin carátula: una nota sobre el color de la paleta.
            Box(capa.background(datos.paleta.surfaceButton), contentAlignment = Alignment.Center) {
                Icon(MetrolistIcons.Rounded.MusicNote, null, Modifier.size(96.dp), tint = datos.paleta.accent)
            }
        } else {
            AsyncImage(url = datos.portada, contentDescription = null, contentScale = ContentScale.Crop, modifier = capa)
        }
    }
}
