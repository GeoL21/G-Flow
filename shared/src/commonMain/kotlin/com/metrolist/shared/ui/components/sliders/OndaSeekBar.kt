/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.components.sliders

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.motion.Motion
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private const val WAVE_PERIOD_S = 1.4f
private const val THUMB_DRAG_SCALE = 1.35f
private val WAVE_AMPLITUDE = 4.dp
private val WAVE_LENGTH = 34.dp
private val STROKE = 4.dp
private val GAP_AFTER_THUMB = 8.dp
private val GAP_BEFORE_THUMB = 4.dp
private val THUMB_WIDTH = 5.dp
private val THUMB_HEIGHT = 22.dp
private val END_DOT = 2.dp
private val BAR_HEIGHT = 30.dp

/**
 * Barra de avance en onda (brief de G-Flow, Fase 2): lo reproducido es una onda senoidal que se
 * desplaza; lo que falta, una línea recta con un punto al final. Al pausar la onda se aplana con
 * Smooth. Fase y amplitud se leen solo al dibujar, así la onda no recompone.
 *
 * [onSeek] se llama igual que el `onValueChange` del Slider al que reemplaza.
 */
@Composable
fun OndaSeekBar(
    progress: Float,
    isPlaying: Boolean,
    color: Color,
    trackColor: Color,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    description: String = "Avance de la canción",
) {
    val density = LocalDensity.current
    val pad = with(density) { (THUMB_WIDTH * THUMB_DRAG_SCALE).toPx() }
    val latestOnSeek by rememberUpdatedState(onSeek)

    var dragFraction by remember { mutableStateOf<Float?>(null) }
    // Tras soltar se muestra la posición elegida hasta que la canción la alcanza (evita un salto atrás).
    var pendingFraction by remember { mutableStateOf<Float?>(null) }
    val clamped = progress.coerceIn(0f, 1f)
    LaunchedEffect(pendingFraction) {
        if (pendingFraction != null) {
            delay(800)
            pendingFraction = null
        }
    }
    val pending = pendingFraction?.takeIf { abs(it - clamped) > 0.01f }
    val shown = dragFraction ?: pending ?: clamped

    val amplitude = remember { Animatable(if (isPlaying) 1f else 0f) }
    LaunchedEffect(isPlaying) {
        amplitude.animateTo(if (isPlaying && !Motion.reduced) 1f else 0f, Motion.smooth(Motion.THRESHOLD_SCALE_ALPHA))
    }
    val dragging = dragFraction != null
    val thumbScale = remember { Animatable(1f) }
    LaunchedEffect(dragging) {
        thumbScale.animateTo(if (dragging) THUMB_DRAG_SCALE else 1f, Motion.interactive(Motion.THRESHOLD_SCALE_ALPHA))
    }

    // La onda solo avanza mientras suena: en pausa no se piden cuadros y la pantalla puede bajar de Hz.
    val phase = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying) {
        if (!isPlaying || Motion.reduced) return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last != 0L) {
                    val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.1f)
                    phase.floatValue = (phase.floatValue + dt / WAVE_PERIOD_S) % 1f
                }
                last = now
            }
        }
    }

    fun fractionAt(x: Float, width: Int): Float = ((x - pad) / (width - 2 * pad).coerceAtLeast(1f)).coerceIn(0f, 1f)

    Spacer(
        modifier =
            modifier
                .fillMaxWidth()
                .height(BAR_HEIGHT)
                .semantics {
                    contentDescription = description
                    progressBarRangeInfo = ProgressBarRangeInfo(shown, 0f..1f)
                    setProgress { target ->
                        latestOnSeek(target.coerceIn(0f, 1f))
                        true
                    }
                }.pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val f = fractionAt(offset.x, size.width)
                        pendingFraction = f
                        latestOnSeek(f)
                    }
                }.pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset -> dragFraction = fractionAt(offset.x, size.width) },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val f = fractionAt(change.position.x, size.width)
                            dragFraction = f
                            latestOnSeek(f)
                        },
                        onDragEnd = {
                            pendingFraction = dragFraction
                            dragFraction = null
                        },
                        onDragCancel = {
                            pendingFraction = dragFraction
                            dragFraction = null
                        },
                    )
                }.drawWithCache {
                    val path = Path()
                    val stroke = STROKE.toPx()
                    val amp = WAVE_AMPLITUDE.toPx()
                    val lambda = WAVE_LENGTH.toPx()
                    val gapAfter = GAP_AFTER_THUMB.toPx()
                    val gapBefore = GAP_BEFORE_THUMB.toPx()
                    val thumbW = THUMB_WIDTH.toPx()
                    val thumbH = THUMB_HEIGHT.toPx()
                    val dot = END_DOT.toPx()
                    val lineStyle = Stroke(width = stroke, cap = StrokeCap.Round)
                    val cy = size.height / 2f
                    val start = pad
                    val end = size.width - pad
                    val step = 2f
                    onDrawBehind {
                        val thumbX = start + shown * (end - start)
                        val a = amp * amplitude.value
                        val shift = phase.floatValue * 2f * PI.toFloat()

                        // Parte reproducida: onda (o recta cuando la amplitud es 0).
                        val activeEnd = thumbX - gapBefore
                        if (activeEnd > start) {
                            path.reset()
                            var x = start
                            path.moveTo(x, cy)
                            while (x < activeEnd) {
                                x = minOf(x + step, activeEnd)
                                // La onda nace y muere en cero en los extremos para no cortar en seco.
                                val edge = minOf((x - start) / lambda, (activeEnd - x) / (lambda / 2f), 1f).coerceAtLeast(0f)
                                val y = cy + a * edge * sin(2f * PI.toFloat() * (x - start) / lambda - shift)
                                path.lineTo(x, y)
                            }
                            drawPath(path, color, style = lineStyle)
                        }

                        // Lo que falta: recta con un punto al final.
                        val restStart = thumbX + gapAfter
                        val restEnd = end - dot * 3f
                        if (restEnd > restStart) {
                            drawLine(trackColor, Offset(restStart, cy), Offset(restEnd, cy), strokeWidth = stroke, cap = StrokeCap.Round)
                        }
                        drawCircle(color, radius = dot, center = Offset(end - dot, cy))

                        // Indicador: barrita vertical redondeada que crece al arrastrar.
                        val s = thumbScale.value
                        val w = thumbW * s
                        val h = thumbH * s
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(thumbX - w / 2f, cy - h / 2f),
                            size = Size(w, h),
                            cornerRadius = CornerRadius(w / 2f, w / 2f),
                        )
                    }
                },
    )
}
